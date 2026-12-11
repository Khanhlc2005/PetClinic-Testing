package org.springframework.samples.petclinic.selenium.namanh;

import java.nio.file.Path;

import org.springframework.samples.petclinic.selenium.common.BaseSeleniumTest;

/** Thư mục ảnh riêng cho kịch bản thú cưng của Nam Anh. */
abstract class PetBaseTest extends BaseSeleniumTest {

	@Override
	protected Path defaultScreenshotDirectory() {
		return Path.of("../docs/namanh/screenshots");
	}

}
