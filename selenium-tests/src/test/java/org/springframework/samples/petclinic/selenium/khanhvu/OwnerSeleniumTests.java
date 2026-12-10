package org.springframework.samples.petclinic.selenium.khanhvu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Automated UI tests for UC03 (Add Owner) and UC04 (Edit Owner) using Selenium WebDriver
 * and the Page Object Model.
 *
 * @author Khanh Vu
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OwnerSeleniumTests {

	private static final String BASE_URL = (System.getProperty("baseUrl") == null
			|| System.getProperty("baseUrl").isBlank()) ? "http://localhost:8080" : System.getProperty("baseUrl");

	private static final boolean HEADLESS = (System.getProperty("headless") == null
			|| System.getProperty("headless").isBlank()) || Boolean.parseBoolean(System.getProperty("headless"));

	private static int createdOwnerId = 11;

	private WebDriver driver;

	private OwnerPage ownerPage;

	@BeforeEach
	void setUp() {
		ChromeOptions options = new ChromeOptions();
		if (HEADLESS) {
			options.addArguments("--headless=new");
		}
		options.addArguments("--window-size=1280,900");
		this.driver = new ChromeDriver(options);
		this.ownerPage = new OwnerPage(this.driver, BASE_URL);
	}

	@AfterEach
	void tearDown() {
		if (this.driver != null) {
			this.driver.quit();
		}
	}

	@Test
	@Order(1)
	@DisplayName("AT-03-01: Add valid owner -> redirects to /owners/{id} and captures auto-hiding success alert")
	void testAddOwnerValid_AT0301() {
		this.ownerPage.openFindOwnersAndClickAdd();
		this.ownerPage.fillOwnerForm("Khanh", "Vu", "1 Tran Hung Dao St.", "Hanoi", "0912345678");
		this.ownerPage.submitForm();

		// Capture immediately via WebDriverWait before the 3-second JS timeout hides #success-message
		String alertText = this.ownerPage.waitForSuccessMessage();
		assertEquals("New Owner Created", alertText);

		String currentUrl = this.ownerPage.getCurrentUrl();
		assertTrue(currentUrl.matches(".*/owners/\\d+"), "Expected redirect to /owners/{id}, got: " + currentUrl);
		createdOwnerId = Integer.parseInt(currentUrl.substring(currentUrl.lastIndexOf('/') + 1));

		assertEquals("Khanh Vu", this.ownerPage.getDetailFullName());
		assertEquals("1 Tran Hung Dao St.", this.ownerPage.getDetailAddress());
		assertEquals("Hanoi", this.ownerPage.getDetailCity());
		assertEquals("0912345678", this.ownerPage.getDetailTelephone());
	}

	@Test
	@Order(2)
	@DisplayName("AT-03-02: Add owner with blank firstName -> stays on form with 'must not be blank'")
	void testAddOwnerBlankFirstName_AT0302() {
		this.ownerPage.openAddOwnerForm();
		this.ownerPage.fillOwnerForm("", "Vu", "1 Tran Hung Dao St.", "Hanoi", "0912345678");
		this.ownerPage.submitForm();

		assertTrue(this.ownerPage.isFormDisplayed());
		assertTrue(this.ownerPage.getCurrentUrl().endsWith("/owners/new"));
		assertEquals("must not be blank", this.ownerPage.getFieldError("firstName"));
	}

	@Test
	@Order(3)
	@DisplayName("AT-03-03: Add owner with invalid telephone -> displays 10-digit error")
	void testAddOwnerInvalidTelephone_AT0303() {
		this.ownerPage.openAddOwnerForm();
		this.ownerPage.fillOwnerForm("Khanh", "Vu", "1 Tran Hung Dao St.", "Hanoi", "09123abcde");
		this.ownerPage.submitForm();

		assertTrue(this.ownerPage.isFormDisplayed());
		assertEquals("Telephone must be a 10-digit number", this.ownerPage.getFieldError("telephone"));
	}

	@Test
	@Order(4)
	@DisplayName("AT-03-04: Add owner with firstName exceeding 30 chars (31 chars) -> displays size error")
	void testAddOwnerFirstNameExceedsMaxLength_AT0304() {
		String thirtyOneChars = "Abcdefghijklmnopqrstuvwxyzabcde";
		assertEquals(31, thirtyOneChars.length());

		this.ownerPage.openAddOwnerForm();
		this.ownerPage.fillOwnerForm(thirtyOneChars, "Vu", "1 Tran Hung Dao St.", "Hanoi", "0912345678");
		this.ownerPage.submitForm();

		assertTrue(this.ownerPage.isFormDisplayed());
		assertEquals("size must be between 0 and 30", this.ownerPage.getFieldError("firstName"));
	}

	@Test
	@Order(5)
	@DisplayName("AT-04-01: Edit owner with valid data -> updates details and captures 'Owner Values Updated'")
	void testEditOwnerValid_AT0401() {
		this.ownerPage.openOwnerDetails(createdOwnerId);
		this.ownerPage.clickEditOwner();
		this.ownerPage.setCity("Da Nang");
		this.ownerPage.setTelephone("0987654321");
		this.ownerPage.submitForm();

		String alertText = this.ownerPage.waitForSuccessMessage();
		assertEquals("Owner Values Updated", alertText);

		assertTrue(this.ownerPage.getCurrentUrl().endsWith("/owners/" + createdOwnerId));
		assertEquals("Da Nang", this.ownerPage.getDetailCity());
		assertEquals("0987654321", this.ownerPage.getDetailTelephone());
	}

	@Test
	@Order(6)
	@DisplayName("AT-04-02: Edit owner with blank lastName -> stays on form with 'must not be blank'")
	void testEditOwnerBlankLastName_AT0402() {
		this.ownerPage.openOwnerDetails(createdOwnerId);
		this.ownerPage.clickEditOwner();
		this.ownerPage.setLastName("");
		this.ownerPage.submitForm();

		assertTrue(this.ownerPage.isFormDisplayed());
		assertTrue(this.ownerPage.getCurrentUrl().endsWith("/owners/" + createdOwnerId + "/edit"));
		assertEquals("must not be blank", this.ownerPage.getFieldError("lastName"));
	}

}
