package org.springframework.samples.petclinic.selenium.trung;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của form thêm thú cưng (/owners/{id}/pets/new). */
class PetFormPage {

	private final WebDriver driver;

	private final WebDriverWait wait;

	/** Tạo page object cho trang đang mở và chờ ô tên thú hiện ra. */
	PetFormPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name")));
	}

	/** Điền tên, ngày sinh (đặt bằng JavaScript vì ô ngày phụ thuộc ngôn ngữ trình duyệt), loại thú rồi bấm gửi. */
	OwnerDetailsPage create(String name, String birthDate, String type) {
		driver.findElement(By.id("name")).sendKeys(name);
		WebElement date = driver.findElement(By.id("birthDate"));
		((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", date, birthDate);
		new Select(driver.findElement(By.id("type"))).selectByVisibleText(type);
		driver.findElement(By.cssSelector("button[type='submit']")).click();
		return new OwnerDetailsPage(driver, wait);
	}

}
