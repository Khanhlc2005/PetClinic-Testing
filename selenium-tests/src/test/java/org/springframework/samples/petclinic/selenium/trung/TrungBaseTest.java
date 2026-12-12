package org.springframework.samples.petclinic.selenium.trung;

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

/**
 * Lớp cha của các test Selenium: mở và đóng Chrome cho mỗi test, chụp ảnh màn hình khi
 * test lỗi (tên ảnh = tên method, ví dụ AT_07_03.png). Chạy với -Dheadless=false để xem
 * trình duyệt.
 *
 * Khi khung Selenium chung của Nam Anh có trên main thì chuyển sang dùng khung đó.
 */
abstract class TrungBaseTest {

	/** Thư mục lưu ảnh chụp, đổi bằng -Dscreenshots.dir=... */
	static final Path SCREENSHOT_DIR = Path.of(System.getProperty("screenshots.dir", "../docs/trung/screenshots"))
		.toAbsolutePath()
		.normalize();

	protected WebDriver driver;

	protected WebDriverWait wait;

	/** Chạy ngay sau thân test (trước khi đóng trình duyệt) để chụp ảnh nếu test lỗi. */
	@RegisterExtension
	final AfterTestExecutionCallback screenshotOnFailure = this::screenshotIfFailed;

	/** Mở Chrome trước mỗi test (headless trừ khi đặt -Dheadless=false). */
	@BeforeEach
	void openBrowser() {
		ChromeOptions options = new ChromeOptions();
		if (!"false".equals(System.getProperty("headless"))) {
			options.addArguments("--headless=new");
		}
		options.addArguments("--window-size=1280,1000", "--lang=en-US");
		driver = new ChromeDriver(options);
		wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	}

	/** Đóng Chrome sau mỗi test. */
	@AfterEach
	void closeBrowser() {
		if (driver != null) {
			driver.quit();
		}
	}

	/** Nếu test vừa chạy bị lỗi thì chụp màn hình và lưu vào thư mục ảnh. */
	private void screenshotIfFailed(ExtensionContext context) throws IOException {
		if (context.getExecutionException().isPresent() && driver != null) {
			byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
			Files.createDirectories(SCREENSHOT_DIR);
			Files.write(SCREENSHOT_DIR.resolve(context.getRequiredTestMethod().getName() + ".png"), png);
		}
	}

}
