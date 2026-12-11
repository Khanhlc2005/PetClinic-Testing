package org.springframework.samples.petclinic.selenium.namanh;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Các thao tác với trang chi tiết chủ nuôi liên quan đến thú cưng. */
final class OwnerPetsPage {

	private final WebDriver driver;

	private final WebDriverWait wait;

	OwnerPetsPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("a[href$='/pets/new']")));
	}

	static OwnerPetsPage open(WebDriver driver, WebDriverWait wait, String baseUrl, int ownerId) {
		driver.get(baseUrl + "/owners/" + ownerId);
		waitForOwnerPage(wait, baseUrl, ownerId);
		return new OwnerPetsPage(driver, wait);
	}

	static void waitForOwnerPage(WebDriverWait wait, String baseUrl, int ownerId) {
		String target = baseUrl + "/owners/" + ownerId;
		wait.until(driver -> {
			String current = driver.getCurrentUrl();
			return current.equals(target) || current.matches(Pattern.quote(target) + ";jsessionid=[^/?#]+");
		});
	}

	PetFormPage addPet() {
		driver.findElement(By.cssSelector("a[href$='/pets/new']")).click();
		return new PetFormPage(driver, wait);
	}

	PetFormPage editPet(String name) {
		WebElement editLink = petRow(name).findElement(By.linkText("Edit Pet"));
		// Thú thử có thể ở rất thấp trên trang khi DB đã có nhiều thú.
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", editLink);
		try {
			wait.until(ExpectedConditions.elementToBeClickable(editLink)).click();
		}
		catch (ElementClickInterceptedException ex) {
			// ChromeDriver đôi khi tính điểm bấm ngoài vùng nhìn thấy sau khi tự cuộn.
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", editLink);
		}
		return new PetFormPage(driver, wait);
	}

	void waitForPet(String name) {
		wait.until(d -> petNames().contains(name));
	}

	List<String> petNames() {
		return driver.findElements(By.cssSelector("table.table-striped tr dl dd:first-of-type"))
			.stream()
			.map(WebElement::getText)
			.toList();
	}

	String petRowText(String name) {
		return petRow(name).getText();
	}

	int petId(String name) {
		String link = petRow(name).findElement(By.linkText("Edit Pet")).getAttribute("href");
		Matcher matcher = Pattern.compile("/pets/(\\d+)/edit").matcher(link);
		if (!matcher.find()) {
			throw new IllegalStateException("Không đọc được mã thú từ liên kết: " + link);
		}
		return Integer.parseInt(matcher.group(1));
	}

	void showPet(String name) {
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", petRow(name));
	}

	String successMessage() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-message"))).getText();
	}

	private WebElement petRow(String name) {
		return driver.findElements(By.cssSelector("table.table-striped tr"))
			.stream()
			.filter(row -> row.findElements(By.cssSelector("dl dd:first-of-type"))
				.stream()
				.anyMatch(value -> value.getText().equals(name)))
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("Không tìm thấy thú: " + name));
	}

}
