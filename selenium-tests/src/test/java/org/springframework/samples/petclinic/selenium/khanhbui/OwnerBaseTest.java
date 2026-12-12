package org.springframework.samples.petclinic.selenium.khanhbui;

import java.nio.file.Path;

import org.springframework.samples.petclinic.selenium.common.BaseSeleniumTest;

/** Giữ cấu hình ảnh riêng của Khánh Bùi trên khung Selenium dùng chung. */
abstract class OwnerBaseTest extends BaseSeleniumTest {

	@Override
	protected Path defaultScreenshotDirectory() {
		return Path.of("../docs/khanhbui/screenshots");
	}

}
