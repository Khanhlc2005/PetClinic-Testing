package org.springframework.samples.petclinic.selenium.trung;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của trang chi tiết chủ nuôi (/owners/{id}). */
class OwnerDetailsPage {

	private final WebDriver driver;

	private final WebDriverWait wait;

	/** Tạo page object cho trang đang mở và chờ bảng thông tin chủ nuôi hiện ra. */
	OwnerDetailsPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//th[normalize-space()='Name']")));
	}

	/** Mở trang chi tiết của chủ nuôi có id cho trước. */
	static OwnerDetailsPage open(WebDriver driver, WebDriverWait wait, int ownerId) {
		driver.get(TrungHttp.BASE_URL + "/owners/" + ownerId);
		return new OwnerDetailsPage(driver, wait);
	}

	/** Tên đầy đủ của chủ nuôi. */
	String name() {
		return driver.findElement(By.xpath("//th[normalize-space()='Name']/following-sibling::td")).getText();
	}

	/**
	 * Nội dung thông báo thành công. Thông báo tự ẩn sau 3 giây nên chờ cho đến khi hiện
	 * rồi đọc ngay.
	 */
	String successMessage() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-message"))).getText();
	}

	/** Dòng bảng của thú có tên cho trước (gồm thông tin thú và các lịch khám). */
	WebElement petRow(String petName) {
		return driver.findElement(By.xpath("//tr[.//dd[normalize-space()='" + petName + "']]"));
	}

	/** Bấm "Add New Pet" và trả về form thú. */
	PetFormPage clickAddPet() {
		driver.findElement(By.cssSelector("a[href$='/pets/new']")).click();
		return new PetFormPage(driver, wait);
	}

	/** Bấm "Add Visit" của thú có tên cho trước và trả về form lịch khám. */
	VisitFormPage clickAddVisit(String petName) {
		petRow(petName).findElement(By.cssSelector("a[href$='/visits/new']")).click();
		return new VisitFormPage(driver, wait);
	}

}
