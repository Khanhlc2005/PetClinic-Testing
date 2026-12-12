package org.springframework.samples.petclinic.selenium.namanh;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Biểu mẫu thêm hoặc sửa thú cưng, dùng cùng các trường name, birthDate và type. */
final class PetFormPage {

	private final WebDriver driver;

	private final WebDriverWait wait;

	PetFormPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("name")));
	}

	PetFormPage enterName(String name) {
		driver.findElement(By.id("name")).clear();
		driver.findElement(By.id("name")).sendKeys(name);
		return this;
	}

	PetFormPage enterBirthDate(String birthDate) {
		// Chrome hiển thị input date theo ngôn ngữ máy; đặt giá trị ISO để ca thử ổn định.
		((JavascriptExecutor) driver).executeScript("const field = arguments[0];"
				+ "field.value = arguments[1];"
				+ "field.dispatchEvent(new Event('input', {bubbles: true}));"
				+ "field.dispatchEvent(new Event('change', {bubbles: true}));",
			driver.findElement(By.id("birthDate")), birthDate);
		return this;
	}

	String ownerName() {
		return driver.findElement(By.cssSelector("form > .form-group > .form-group .col-sm-10 span")).getText();
	}

	String fieldValue(String field) {
		return driver.findElement(By.id(field)).getAttribute("value");
	}

	PetFormPage selectType(String type) {
		new Select(driver.findElement(By.id("type"))).selectByVisibleText(type);
		return this;
	}

	OwnerPetsPage submitSuccessfully(String baseUrl, int ownerId) {
		driver.findElement(By.cssSelector("form button[type='submit']")).click();
		OwnerPetsPage.waitForOwnerPage(wait, baseUrl, ownerId);
		return new OwnerPetsPage(driver, wait);
	}

	PetFormPage submitWithErrors(String field) {
		driver.findElement(By.cssSelector("form button[type='submit']")).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".has-error #" + field)));
		return this;
	}

	String fieldError(String field) {
		return driver.findElement(By.cssSelector(".has-error:has(#" + field + ") .help-inline")).getText();
	}

}
