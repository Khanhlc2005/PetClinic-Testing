package org.springframework.samples.petclinic.selenium.khanhbui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của trang tìm chủ nuôi (/owners/find). */
class FindOwnersPage {

	private final WebDriver driver;

	private final WebDriverWait wait;

	/** Tạo page object với trình duyệt và bộ chờ đang dùng. */
	FindOwnersPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
	}

	/** Mở trang tìm chủ nuôi và chờ ô nhập họ hiện ra. */
	FindOwnersPage open() {
		driver.get(OwnerHttp.BASE_URL + "/owners/find");
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("lastName")));
		return this;
	}

	/** Nhập họ (có thể rỗng hoặc toàn khoảng trắng) rồi bấm Find Owner. */
	void search(String lastName) {
		driver.findElement(By.id("lastName")).clear();
		driver.findElement(By.id("lastName")).sendKeys(lastName);
		driver.findElement(By.cssSelector("#search-owner-form button[type='submit']")).click();
		wait.until(d -> !d.getCurrentUrl().endsWith("/owners/find"));
	}

	/** Lấy nội dung thông báo lỗi hiện dưới ô nhập họ. */
	String errorText() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#lastNameGroup .help-inline p")))
			.getText();
	}

}
