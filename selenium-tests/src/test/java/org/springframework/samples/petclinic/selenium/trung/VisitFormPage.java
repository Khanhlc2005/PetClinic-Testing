package org.springframework.samples.petclinic.selenium.trung;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của form thêm lịch khám (/owners/{ownerId}/pets/{petId}/visits/new). */
class VisitFormPage {

	private final WebDriver driver;

	private final WebDriverWait wait;

	/** Tạo page object cho trang đang mở và chờ ô ngày hiện ra. */
	VisitFormPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("date")));
	}

	/** Mở form lịch khám của một thú. */
	static VisitFormPage open(WebDriver driver, WebDriverWait wait, int ownerId, int petId) {
		driver.get(TrungHttp.BASE_URL + "/owners/" + ownerId + "/pets/" + petId + "/visits/new");
		return new VisitFormPage(driver, wait);
	}

	/** Đặt ngày bằng JavaScript (ô ngày của Chrome phụ thuộc ngôn ngữ nên sendKeys không ổn định). */
	VisitFormPage setDate(String isoDate) {
		((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", dateInput(), isoDate);
		return this;
	}

	/** Nhập mô tả (xóa nội dung cũ trước). */
	VisitFormPage setDescription(String description) {
		WebElement input = driver.findElement(By.id("description"));
		input.clear();
		input.sendKeys(description);
		return this;
	}

	/** Bấm "Add Visit". */
	void submit() {
		driver.findElement(By.cssSelector("button[type='submit']")).click();
	}

	/** Gửi form và chờ về trang chi tiết chủ nuôi. */
	OwnerDetailsPage submitExpectingSuccess() {
		submit();
		return new OwnerDetailsPage(driver, wait);
	}

	WebElement dateInput() {
		return driver.findElement(By.id("date"));
	}

	/** Giá trị hiện tại của ô ngày. */
	String dateValue() {
		return dateInput().getAttribute("value");
	}

	/** Thông báo lỗi dưới một trường ("date" hoặc "description"), chờ cho đến khi hiện. */
	String fieldError(String field) {
		By by = By.xpath("//label[@for='" + field + "']/following-sibling::div//span[@class='help-inline']");
		return wait.until(ExpectedConditions.visibilityOfElementLocated(by)).getText();
	}

	/** Tất cả thông báo lỗi đang hiện trên form (rỗng nếu không có lỗi). */
	List<WebElement> errors() {
		return driver.findElements(By.cssSelector(".help-inline"));
	}

	/** Văn bản của bảng "Previous Visits" (bảng thứ hai trên trang). */
	String previousVisitsText() {
		return driver.findElement(By.xpath("(//table)[2]")).getText();
	}

}
