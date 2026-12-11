package org.springframework.samples.petclinic.selenium.trung;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Kịch bản Selenium của Trung cho UC07 (thêm lịch khám) và UC08 (xem danh sách bác sĩ).
 * Kết quả mong đợi lấy từ SRS (docs/trung/01-srs-uc07-uc08.md).
 */
class VisitVetSeleniumTests extends TrungBaseTest {

	private static String prefix;

	@BeforeAll
	static void init() {
		prefix = TrungHttp.uniquePrefix();
	}

	/** Tạo chủ nuôi và thú mới (bằng HTTP cho nhanh), trả về {ownerId, petId}. */
	private int[] ownerWithPet(String suffix) {
		int ownerId = TrungHttp.createOwner("Visit", prefix + suffix);
		int petId = TrungHttp.createPet(ownerId, prefix + suffix + "Pet", "cat");
		return new int[] { ownerId, petId };
	}

	/** AT-07-01: thêm lịch khám hợp lệ; thông báo thành công hiện ngay và lịch mới nằm trong bảng của thú. */
	@Test
	@DisplayName("AT-07-01 add a valid visit")
	void AT_07_01() {
		int[] ids = ownerWithPet("A1");
		String date = LocalDate.now().plusDays(3).toString();
		String description = prefix + " checkup";

		VisitFormPage form = VisitFormPage.open(driver, wait, ids[0], ids[1]);
		form.setDate(date).setDescription(description);
		OwnerDetailsPage details = form.submitExpectingSuccess();

		assertThat(details.successMessage()).isEqualTo("Your visit has been booked");
		// Lần đầu chưa có cookie nên Tomcat có thể thêm ;jsessionid vào địa chỉ.
		assertThat(driver.getCurrentUrl()).matches(".*/owners/" + ids[0] + "(;jsessionid=\\w+)?$");
		assertThat(details.petRow(prefix + "A1Pet").getText()).contains(date).contains(description);
	}

	/** AT-07-02: để trống mô tả thì form hiện lại với lỗi ở ô mô tả và không lưu gì. */
	@Test
	@DisplayName("AT-07-02 missing description is rejected")
	void AT_07_02() {
		int[] ids = ownerWithPet("A2");
		String date = LocalDate.now().plusDays(3).toString();

		VisitFormPage form = VisitFormPage.open(driver, wait, ids[0], ids[1]);
		form.setDate(date).setDescription("");
		form.submit();

		assertThat(form.fieldError("description")).isNotBlank();
		assertThat(driver.getCurrentUrl()).endsWith("/visits/new");
		assertThat(TrungHttp.get("/owners/" + ids[0]).body()).doesNotContain(date);
	}

	/**
	 * AT-07-03: ngày hôm qua. Bước 1: trình duyệt chặn vì ô ngày có min = ngày mai (không
	 * gửi gì lên server). Bước 2: bỏ thuộc tính min bằng JavaScript rồi gửi lại, khi đó
	 * server phải tự từ chối với thông báo "must be in the future" và không lưu.
	 */
	@Test
	@DisplayName("AT-07-03 yesterday is blocked by the browser and rejected by the server")
	void AT_07_03() {
		int[] ids = ownerWithPet("A3");
		String yesterday = LocalDate.now().minusDays(1).toString();
		String description = prefix + " past visit";
		JavascriptExecutor js = (JavascriptExecutor) driver;

		VisitFormPage form = VisitFormPage.open(driver, wait, ids[0], ids[1]);
		form.setDate(yesterday).setDescription(description);

		// Bước 1: trình duyệt chặn. Đặt dấu trên trang; nếu form được gửi thì trang tải lại và mất dấu.
		js.executeScript("window.__trgMarker = 1;");
		form.submit();
		assertThat(js.executeScript("return arguments[0].validity.rangeUnderflow;", form.dateInput()))
			.as("browser reports rangeUnderflow")
			.isEqualTo(true);
		boolean reloaded;
		try {
			new WebDriverWait(driver, Duration.ofSeconds(1))
				.until(d -> ((JavascriptExecutor) d).executeScript("return window.__trgMarker;") == null);
			reloaded = true;
		}
		catch (TimeoutException e) {
			reloaded = false;
		}
		assertThat(reloaded).as("browser must not submit an out-of-range date").isFalse();
		assertThat(form.errors()).isEmpty();

		// Bước 2: bỏ min rồi gửi, kiểm tra server.
		js.executeScript("arguments[0].removeAttribute('min');", form.dateInput());
		form.submit();
		assertThat(form.fieldError("date")).isEqualTo("Visit date must be in the future");
		assertThat(TrungHttp.get("/owners/" + ids[0]).body()).doesNotContain(description);
	}

	/** AT-08-01: danh sách bác sĩ hiện 5 bác sĩ ở trang 1, đúng chuyên khoa ("none" khi không có). */
	@Test
	@DisplayName("AT-08-01 vet list shows names and specialties")
	void AT_08_01() {
		VetListPage page = VetListPage.open(driver, wait, null);

		assertThat(page.rows()).containsExactly("James Carter | none", "Helen Leary | radiology",
				"Linda Douglas | dentistry surgery", "Rafael Ortega | surgery", "Henry Stevens | radiology");
		assertThat(page.hasNext()).isTrue();
		assertThat(page.hasPrevious()).isFalse();
	}

	/** AT-08-02: sang trang 2 (1 bác sĩ), rồi về trang 1 bằng liên kết "first". */
	@Test
	@DisplayName("AT-08-02 move to page 2 and back to page 1")
	void AT_08_02() {
		VetListPage page = VetListPage.open(driver, wait, null).clickPage(2);
		assertThat(driver.getCurrentUrl()).endsWith("/vets.html?page=2");
		assertThat(page.rows()).containsExactly("Sharon Jenkins | none");
		assertThat(page.hasNext()).isFalse();
		assertThat(page.hasPrevious()).isTrue();

		page = page.clickFirst();
		assertThat(driver.getCurrentUrl()).endsWith("/vets.html?page=1");
		assertThat(page.rows()).hasSize(5);
	}

	/** AT-07-04: luồng đầy đủ bằng giao diện: thêm chủ nuôi, thêm thú, thêm lịch khám, rồi kiểm tra kết quả. */
	@Test
	@DisplayName("AT-07-04 full flow: owner, pet, visit")
	void AT_07_04() {
		String lastName = prefix + "Flow";
		String petName = prefix + "Rex";
		String date = LocalDate.now().plusDays(7).toString();
		String description = prefix + " vaccination";

		OwnerDetailsPage details = OwnerFormPage.open(driver, wait)
			.create("Flow", lastName, "5 Flow Street", "Hue", "0987654321");
		assertThat(details.name()).isEqualTo("Flow " + lastName);

		details = details.clickAddPet().create(petName, "2021-05-06", "dog");
		assertThat(details.petRow(petName).getText()).contains("2021-05-06").contains("dog");

		VisitFormPage form = details.clickAddVisit(petName);
		assertThat(form.dateValue()).isEqualTo(LocalDate.now().plusDays(1).toString());
		form.setDate(date).setDescription(description);
		details = form.submitExpectingSuccess();

		assertThat(details.successMessage()).isEqualTo("Your visit has been booked");
		assertThat(details.petRow(petName).getText()).contains(date).contains(description);
	}

}
