package org.springframework.samples.petclinic.selenium.khanhvu;

import java.nio.file.Path;

import org.springframework.samples.petclinic.selenium.common.BaseSeleniumTest;

/**
 * Shared Selenium test base for Khanh Vu's UC03 and UC04 tests, built on the team's
 * {@link BaseSeleniumTest} framework (automatic failure screenshot capture and headless
 * Chrome configuration).
 *
 * @author Khanh Vu
 */
abstract class KhanhVuBaseTest extends BaseSeleniumTest {

	@Override
	protected Path defaultScreenshotDirectory() {
		return Path.of("../docs/khanhvu/screenshots");
	}

	protected final OwnerPage ownerPage() {
		return new OwnerPage(driver, baseUrl());
	}

}
