package org.springframework.samples.petclinic.selenium.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Cấu hình trình duyệt, chờ tường minh và ảnh minh chứng dùng chung cho các nhóm. */
public abstract class BaseSeleniumTest {

	protected WebDriver driver;

	protected WebDriverWait wait;

	/** Ảnh lỗi được chụp trước khi @AfterEach đóng trình duyệt. */
	@RegisterExtension
	protected final AfterTestExecutionCallback screenshotOnFailure = this::captureIfFailed;

	/** Mỗi nhóm chọn thư mục ảnh mặc định của mình. */
	protected abstract Path defaultScreenshotDirectory();

	protected final String baseUrl() {
		return System.getProperty("baseUrl", "http://localhost:8080").replaceAll("/+$", "");
	}

	protected final Path screenshotDirectory() {
		return Path.of(System.getProperty("screenshots.dir", defaultScreenshotDirectory().toString()))
			.toAbsolutePath()
			.normalize();
	}

	/** Mặc định chạy ẩn; dùng -Dheadless=false để theo dõi Chrome. */
	@BeforeEach
	protected void openBrowser() {
		ChromeOptions options = new ChromeOptions();
		if (!"false".equals(System.getProperty("headless"))) {
			options.addArguments("--headless=new");
		}
		options.addArguments("--window-size=1280,1000", "--lang=en-US");
		driver = new ChromeDriver(options);
		wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	}

	@AfterEach
	protected void closeBrowser() {
		if (driver != null) {
			driver.quit();
		}
	}

	/** Chụp ảnh chủ động sau một bước thành công để đưa vào báo cáo. */
	protected final Path captureEvidence(String fileName) {
		if (driver == null) {
			throw new IllegalStateException("Trình duyệt chưa được khởi tạo");
		}
		Path target = screenshotDirectory().resolve(fileName).normalize();
		if (!target.getParent().equals(screenshotDirectory())) {
			throw new IllegalArgumentException("Tên ảnh không hợp lệ: " + fileName);
		}
		try {
			Files.createDirectories(screenshotDirectory());
			Files.write(target, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
			return target;
		}
		catch (IOException ex) {
			throw new IllegalStateException("Không lưu được ảnh: " + target, ex);
		}
	}

	private void captureIfFailed(ExtensionContext context) {
		if (context.getExecutionException().isPresent() && driver != null) {
			captureEvidence(context.getRequiredTestMethod().getName() + ".png");
		}
	}

}
