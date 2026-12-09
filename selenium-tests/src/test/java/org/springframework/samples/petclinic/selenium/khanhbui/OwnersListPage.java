package org.springframework.samples.petclinic.selenium.khanhbui;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của trang danh sách chủ nuôi (/owners). */
class OwnersListPage {

	private final WebDriver driver;

	private final WebDriverWait wait;

	/** Tạo page object cho trang đang mở và chờ bảng chủ nuôi hiện ra. */
	OwnersListPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("owners")));
	}

	/** Mở trực tiếp /owners kèm chuỗi query (ví dụ "?page=2") rồi trả về page object. */
	static OwnersListPage open(WebDriver driver, WebDriverWait wait, String query) {
		driver.get(OwnerHttp.BASE_URL + "/owners" + query);
		return new OwnersListPage(driver, wait);
	}

	/** Đếm số dòng chủ nuôi trong bảng. */
	int rowCount() {
		return driver.findElements(By.cssSelector("#owners tbody tr")).size();
	}

	/** Lấy tên đầy đủ (tên + họ) của các chủ nuôi trong bảng, theo thứ tự hiển thị. */
	List<String> names() {
		return driver.findElements(By.cssSelector("#owners tbody tr td:first-child a"))
			.stream()
			.map(e -> e.getText())
			.toList();
	}

	/** Thanh phân trang chỉ hiện khi có nhiều hơn 1 trang. */
	boolean hasPagination() {
		return !driver.findElements(By.cssSelector(".fa-step-forward")).isEmpty();
	}

	/** Kiểm tra có liên kết đến trang số {@code page} hay không. */
	boolean hasPageLink(int page) {
		return !driver.findElements(By.linkText(String.valueOf(page))).isEmpty();
	}

	/** Bấm liên kết sang trang số {@code page} và trả về page object của trang mới. */
	OwnersListPage goToPage(int page) {
		driver.findElement(By.linkText(String.valueOf(page))).click();
		wait.until(ExpectedConditions.urlContains("page=" + page));
		return new OwnersListPage(driver, wait);
	}

	/** Bấm vào tên một chủ nuôi để mở trang chi tiết. */
	void clickOwner(String fullName) {
		driver.findElement(By.linkText(fullName)).click();
	}

}
