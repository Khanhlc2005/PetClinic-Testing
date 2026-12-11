package org.springframework.samples.petclinic.selenium.trung;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của form thêm chủ nuôi (/owners/new). */
class OwnerFormPage {

	private final WebDriver driver;

	private final WebDriverWait wait;

	private OwnerFormPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
	}

	/** Mở form và chờ ô tên hiện ra. */
	static OwnerFormPage open(WebDriver driver, WebDriverWait wait) {
		driver.get(TrungHttp.BASE_URL + "/owners/new");
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstName")));
		return new OwnerFormPage(driver, wait);
	}

	/** Điền đủ năm trường rồi bấm nút thêm; trả về trang chi tiết chủ nuôi. */
	OwnerDetailsPage create(String firstName, String lastName, String address, String city, String telephone) {
		type("firstName", firstName);
		type("lastName", lastName);
		type("address", address);
		type("city", city);
		type("telephone", telephone);
		driver.findElement(By.cssSelector("button[type='submit']")).click();
		return new OwnerDetailsPage(driver, wait);
	}

	private void type(String id, String value) {
		driver.findElement(By.id(id)).sendKeys(value);
	}

}
