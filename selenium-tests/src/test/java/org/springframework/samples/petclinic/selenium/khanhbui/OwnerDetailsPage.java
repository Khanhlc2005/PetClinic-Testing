package org.springframework.samples.petclinic.selenium.khanhbui;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của trang chi tiết chủ nuôi (/owners/{id}). */
class OwnerDetailsPage {

	private final WebDriver driver;

	/** Tạo page object cho trang đang mở và chờ bảng thông tin chủ nuôi hiện ra. */
	OwnerDetailsPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//th[normalize-space()='Name']")));
	}

	/** Mở trang chi tiết của chủ nuôi có id cho trước. */
	static OwnerDetailsPage open(WebDriver driver, WebDriverWait wait, int ownerId) {
		driver.get(OwnerHttp.BASE_URL + "/owners/" + ownerId);
		return new OwnerDetailsPage(driver, wait);
	}

	/** Tên đầy đủ của chủ nuôi (tên + họ). */
	String name() {
		return field("Name");
	}

	/** Địa chỉ của chủ nuôi. */
	String address() {
		return field("Address");
	}

	/** Thành phố của chủ nuôi. */
	String city() {
		return field("City");
	}

	/** Số điện thoại của chủ nuôi. */
	String telephone() {
		return field("Telephone");
	}

	/** Danh sách các dòng thú; nội dung mỗi dòng gồm thông tin thú và lịch khám. */
	List<WebElement> pets() {
		return driver.findElements(By.xpath("(//table[contains(@class,'table-striped')])[2]/tbody/tr"));
	}

	/** Tên của tất cả thú của chủ nuôi. */
	List<String> petNames() {
		return driver.findElements(By.xpath("//dl/dd[1]")).stream().map(e -> e.getText()).toList();
	}

	/** Nội dung dòng của một thú (thông tin thú và các lịch khám). */
	String petText(String petName) {
		return pets().stream().filter(r -> r.getText().contains(petName)).findFirst().orElseThrow().getText();
	}

	/** Lấy giá trị bên cạnh một tiêu đề trong bảng thông tin chủ nuôi. */
	private String field(String header) {
		return driver.findElement(By.xpath("//th[normalize-space()='" + header + "']/following-sibling::td")).getText();
	}

}
