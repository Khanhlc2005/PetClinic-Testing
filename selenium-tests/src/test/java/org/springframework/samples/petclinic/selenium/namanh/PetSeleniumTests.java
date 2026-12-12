package org.springframework.samples.petclinic.selenium.namanh;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Sáu kịch bản Selenium cho UC05 và UC06, mỗi ca dùng dữ liệu đầu vào độc lập. */
class PetSeleniumTests extends PetBaseTest {

	@Test
	@DisplayName("AT-05-01 Thêm thú cưng hợp lệ")
	void AT_05_01() {
		String name = uniqueName("NamAnh");
		String birthDate = LocalDate.now().minusDays(1).toString();
		OwnerPetsPage details = OwnerPetsPage.open(driver, wait, baseUrl(), 1);
		PetFormPage form = details.addPet();
		assertThat(form.ownerName()).isEqualTo("George Franklin");

		OwnerPetsPage result = form.enterName(name)
			.enterBirthDate(birthDate)
			.selectType("cat")
			.submitSuccessfully(baseUrl(), 1);

		assertThat(result.successMessage()).contains("New Pet has been Added");
		captureEvidence("AT_05_01_success.png");
		result.waitForPet(name);
		assertThat(result.petNames()).contains(name);
		assertThat(result.petRowText(name)).contains(birthDate, "cat");
	}

	@Test
	@DisplayName("AT-05-02 Từ chối thêm thú trùng tên")
	void AT_05_02() {
		OwnerPetsPage before = OwnerPetsPage.open(driver, wait, baseUrl(), 1);
		List<String> namesBefore = before.petNames();
		assertThat(namesBefore).contains("Leo");

		PetFormPage form = before.addPet()
			.enterName("Leo")
			.enterBirthDate(LocalDate.now().minusDays(1).toString())
			.selectType("cat")
			.submitWithErrors("name");

		assertThat(form.fieldError("name")).isNotBlank();
		captureEvidence("AT_05_02_error.png");
		assertThat(OwnerPetsPage.open(driver, wait, baseUrl(), 1).petNames()).containsExactlyElementsOf(namesBefore);
	}

	@Test
	@DisplayName("AT-05-03 Từ chối thêm thú thiếu ngày sinh")
	void AT_05_03() {
		OwnerPetsPage before = OwnerPetsPage.open(driver, wait, baseUrl(), 1);
		List<String> namesBefore = before.petNames();
		String name = uniqueName("ThieuNgay");

		PetFormPage form = before.addPet().enterName(name).selectType("cat").submitWithErrors("birthDate");

		assertThat(form.fieldError("birthDate")).isNotBlank();
		captureEvidence("AT_05_03_error.png");
		assertThat(OwnerPetsPage.open(driver, wait, baseUrl(), 1).petNames()).containsExactlyElementsOf(namesBefore);
	}

	@Test
	@DisplayName("AT-05-04 Từ chối thêm thú có ngày sinh tương lai")
	void AT_05_04() {
		OwnerPetsPage before = OwnerPetsPage.open(driver, wait, baseUrl(), 1);
		List<String> namesBefore = before.petNames();
		String name = uniqueName("NgayTuongLai");

		PetFormPage form = before.addPet()
			.enterName(name)
			.enterBirthDate(LocalDate.now().plusDays(1).toString())
			.selectType("cat")
			.submitWithErrors("birthDate");

		assertThat(form.fieldError("birthDate")).isNotBlank();
		captureEvidence("AT_05_04_error.png");
		assertThat(OwnerPetsPage.open(driver, wait, baseUrl(), 1).petNames()).containsExactlyElementsOf(namesBefore);
	}

	@Test
	@DisplayName("AT-06-01 Sửa hợp lệ thú vừa tạo")
	void AT_06_01() {
		String oldName = uniqueName("TruocSua");
		String newName = uniqueName("SauSua");
		OwnerPetsPage before = createPet(oldName);
		List<String> namesBefore = before.petNames();
		int petId = before.petId(oldName);

		OwnerPetsPage result = before.editPet(oldName).enterName(newName).selectType("dog")
			.submitSuccessfully(baseUrl(), 1);

		assertThat(result.successMessage()).contains("Pet details has been edited");
		captureEvidence("AT_06_01_success.png");
		result.waitForPet(newName);
		assertThat(result.petNames()).doesNotContain(oldName).contains(newName).hasSameSizeAs(namesBefore);
		assertThat(result.petRowText(newName)).contains(LocalDate.now().minusDays(1).toString(), "dog");
		assertThat(result.petId(newName)).isEqualTo(petId);
		result.showPet(newName);
		captureEvidence("AT_06_01_data.png");
	}

	@Test
	@DisplayName("AT-06-02 Từ chối sửa thú thành tên trùng")
	void AT_06_02() {
		String name = uniqueName("SuaTrung");
		OwnerPetsPage before = createPet(name);
		List<String> namesBefore = before.petNames();
		assertThat(namesBefore).contains("Leo");

		PetFormPage form = before.editPet(name).enterName("Leo").submitWithErrors("name");

		assertThat(form.fieldError("name")).isNotBlank();
		captureEvidence("AT_06_02_error.png");
		OwnerPetsPage after = OwnerPetsPage.open(driver, wait, baseUrl(), 1);
		assertThat(after.petNames()).containsExactlyElementsOf(namesBefore);
		assertThat(after.petRowText(name)).contains("cat");
	}

	private OwnerPetsPage createPet(String name) {
		return OwnerPetsPage.open(driver, wait, baseUrl(), 1)
			.addPet()
			.enterName(name)
			.enterBirthDate(LocalDate.now().minusDays(1).toString())
			.selectType("cat")
			.submitSuccessfully(baseUrl(), 1);
	}

	private String uniqueName(String prefix) {
		return prefix + Long.toString(System.currentTimeMillis(), 36);
	}

}
