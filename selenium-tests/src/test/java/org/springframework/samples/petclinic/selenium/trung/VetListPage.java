package org.springframework.samples.petclinic.selenium.trung;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Page Object của trang danh sách bác sĩ (/vets.html). */
class VetListPage {

	private final WebDriver driver;

	private final WebDriverWait wait;

	/** Tạo page object cho trang đang mở và chờ bảng bác sĩ hiện ra. */
	VetListPage(WebDriver driver, WebDriverWait wait) {
		this.driver = driver;
		this.wait = wait;
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("vets")));
	}

	/** Mở trang danh sách (page = null nghĩa là không có tham số). */
	static VetListPage open(WebDriver driver, WebDriverWait wait, Integer page) {
		driver.get(TrungHttp.BASE_URL + "/vets.html" + (page == null ? "" : "?page=" + page));
		return new VetListPage(driver, wait);
	}

	/** Các dòng bảng, mỗi dòng dạng "Tên | chuyên khoa". */
	List<String> rows() {
		return driver.findElements(By.cssSelector("#vets tbody tr"))
			.stream()
			.map(tr -> tr.findElement(By.xpath("td[1]")).getText().trim() + " | "
					+ tr.findElement(By.xpath("td[2]")).getText().trim().replaceAll("\\s+", " "))
			.toList();
	}

	/** Bấm liên kết đến một số trang (ví dụ 2) và chờ trang mới. */
	VetListPage clickPage(int page) {
		return clickAndReload(By.xpath("//a[normalize-space()='" + page + "' and contains(@href,'page=" + page + "')]"));
	}

	/** Bấm liên kết "first" (về trang 1). */
	VetListPage clickFirst() {
		return clickAndReload(By.cssSelector("a.fa-fast-backward"));
	}

	/** Bấm liên kết "next". */
	VetListPage clickNext() {
		return clickAndReload(By.cssSelector("a.fa-step-forward"));
	}

	/** Bấm liên kết "previous". */
	VetListPage clickPrevious() {
		return clickAndReload(By.cssSelector("a.fa-step-backward"));
	}

	/** Trang có liên kết "next" hay không. */
	boolean hasNext() {
		return !driver.findElements(By.cssSelector("a.fa-step-forward")).isEmpty();
	}

	/** Trang có liên kết "previous" hay không. */
	boolean hasPrevious() {
		return !driver.findElements(By.cssSelector("a.fa-step-backward")).isEmpty();
	}

	/** Bấm liên kết, chờ trang cũ biến mất (staleness) rồi tạo page object cho trang mới. */
	private VetListPage clickAndReload(By link) {
		WebElement oldTable = driver.findElement(By.id("vets"));
		driver.findElement(link).click();
		wait.until(ExpectedConditions.stalenessOf(oldTable));
		return new VetListPage(driver, wait);
	}

}
