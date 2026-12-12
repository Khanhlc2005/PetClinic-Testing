package org.springframework.samples.petclinic.selenium.khanhvu;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.samples.petclinic.selenium.khanhvu.OwnerBlackBoxDb.OwnerRow;

/**
 * Automated black-box test suite for UC03 (Add Owner) and UC04 (Edit Owner), implementing
 * all 27 test cases (BB-03-01 to BB-03-15 and BB-04-01 to BB-04-12) from Khanh Vu's
 * black-box specification.
 *
 * <p>Expected results strictly follow the SRS (FR-03-01..FR-03-12 and FR-04-01..FR-04-10)
 * rather than current buggy code. Consequently, BB-03-15 (BUG-002), BB-04-02 (BUG-001),
 * and BB-04-11 (BUG-003) intentionally fail against the unmodified SUT and capture
 * failure screenshots via {@link KhanhVuBaseTest}.
 *
 * @author Khanh Vu
 */
class Uc03Uc04BlackBoxTests extends KhanhVuBaseTest {

	// Nominal valid dataset (VD) for UC03
	private static final String VD_FIRST = "Khanh";

	private static final String VD_LAST = "Vu";

	private static final String VD_ADDR = "1 Tran Hung Dao St.";

	private static final String VD_CITY = "Hanoi";

	private static final String VD_TEL = "0912345678";

	// Editable owner template (OW11) for UC04
	private static final String OW11_FIRST = "Linh";

	private static final String OW11_LAST = "Nguyen";

	private static final String OW11_ADDR = "12 Le Loi St.";

	private static final String OW11_CITY = "Hanoi";

	private static final String OW11_TEL = "0987654321";

	// Existing sample owner ID 1 (OW1 from data.sql), duplicate target for BB-04-11
	private static final String OW1_FIRST = "George";

	private static final String OW1_LAST = "Franklin";

	private static final String OW1_ADDR = "110 W. Liberty St.";

	private static final String OW1_CITY = "Madison";

	private static final String OW1_TEL = "6085551023";

	// Exact boundary strings from SRS / Appendix B
	private static final String TD_FN30 = "Abcdefghijklmnopqrstuvwxyzabcd";

	private static final String TD_FN31 = "Abcdefghijklmnopqrstuvwxyzabcde";

	private static final String TD_LN30 = "Vuabcdefghijklmnopqrstuvwxyzab";

	private static final String TD_LN31 = "Vuabcdefghijklmnopqrstuvwxyzabc";

	private static final String TD_CT80 = "C" + "abcdefghij".repeat(7) + "abcdefghi";

	private static final String TD_CT81 = "C" + "abcdefghij".repeat(8);

	private static final String TD_AD255 = "S" + "abcdefghij".repeat(25) + "abcd";

	private static final String TD_AD256 = "S" + "abcdefghij".repeat(25) + "abcde";

	// Expected error & success messages from SRS
	private static final String ERR_BLANK = "must not be blank";

	private static final String ERR_SIZE_30 = "size must be between 0 and 30";

	private static final String ERR_SIZE_80 = "size must be between 0 and 80";

	private static final String ERR_SIZE_255 = "size must be between 0 and 255";

	private static final String ERR_TEL_10 = "Telephone must be a 10-digit number";

	private static final String ERR_DUPLICATE = "An owner with the same first name, last name, address, city and telephone already exists.";

	private static final String MSG_CREATED = "New Owner Created";

	private static final String MSG_UPDATED = "Owner Values Updated";

	private static final Pattern OWNER_URL_ID = Pattern.compile(".*/owners/(\\d+)$");

	private final OwnerBlackBoxDb db = new OwnerBlackBoxDb();

	private OwnerBlackBoxHttp http() {
		return new OwnerBlackBoxHttp(baseUrl());
	}

	private int extractOwnerId(String url) {
		Matcher matcher = OWNER_URL_ID.matcher(url);
		assertThat(matcher.matches()).as("Expected redirect to /owners/{id} but URL was %s", url).isTrue();
		return Integer.parseInt(matcher.group(1));
	}

	private int seedEditableOwner() {
		return http().createOwner(OW11_FIRST, OW11_LAST, OW11_ADDR, OW11_CITY, OW11_TEL);
	}

	private void assertAddRejectedSingleField(String firstName, String lastName, String address, String city,
			String telephone, String offendingFieldId, String expectedErrorSubstring) {
		List<OwnerRow> before = this.db.allOwners();
		OwnerPage page = ownerPage();
		page.openFindOwnersAndClickAdd();
		page.fillOwnerForm(firstName, lastName, address, city, telephone);
		page.submitForm();

		assertThat(page.isFormDisplayed()).as("Form must redisplay on validation failure").isTrue();
		assertThat(page.getFieldError(offendingFieldId))
			.as("Inline error for %s", offendingFieldId)
			.contains(expectedErrorSubstring);
		assertThat(driver.findElements(By.cssSelector("div.form-group.has-error")))
			.as("Exactly one field group should be marked invalid")
			.hasSize(1);
		assertThat(this.db.allOwners())
			.as("Database owners table must remain unchanged on invalid add")
			.containsExactlyElementsOf(before);
	}

	private OwnerRow assertAddSucceeded(String firstName, String lastName, String address, String city,
			String telephone) {
		int beforeCount = this.db.allOwners().size();
		OwnerPage page = ownerPage();
		page.openFindOwnersAndClickAdd();
		page.fillOwnerForm(firstName, lastName, address, city, telephone);
		page.submitForm();

		String banner = page.waitForSuccessMessage();
		assertThat(banner).contains(MSG_CREATED);

		int createdId = extractOwnerId(page.getCurrentUrl());
		assertThat(page.getDetailFullName()).isEqualTo(firstName + " " + lastName);
		assertThat(page.getDetailAddress()).isEqualTo(address);
		assertThat(page.getDetailCity()).isEqualTo(city);
		assertThat(page.getDetailTelephone()).isEqualTo(telephone);

		assertThat(this.db.allOwners()).hasSize(beforeCount + 1);
		OwnerRow row = this.db.findById(createdId)
			.orElseThrow(() -> new AssertionError("Owner id=" + createdId + " not found in MySQL"));
		assertThat(row.firstName()).isEqualTo(firstName);
		assertThat(row.lastName()).isEqualTo(lastName);
		assertThat(row.address()).isEqualTo(address);
		assertThat(row.city()).isEqualTo(city);
		assertThat(row.telephone()).isEqualTo(telephone);
		return row;
	}

	private void assertEditRejectedSingleField(int ownerId, String offendingFieldId, String invalidValue,
			String expectedErrorSubstring) {
		OwnerRow original = this.db.findById(ownerId).orElseThrow();
		OwnerPage page = ownerPage();
		page.openOwnerDetails(ownerId);
		page.clickEditOwner();
		switch (offendingFieldId) {
			case "firstName" -> page.setFirstName(invalidValue);
			case "lastName" -> page.setLastName(invalidValue);
			case "address" -> page.setAddress(invalidValue);
			case "city" -> page.setCity(invalidValue);
			case "telephone" -> page.setTelephone(invalidValue);
			default -> throw new IllegalArgumentException("Unknown field: " + offendingFieldId);
		}
		page.submitForm();

		assertThat(page.isFormDisplayed()).as("Edit form must redisplay on validation failure").isTrue();
		assertThat(page.getFieldError(offendingFieldId))
			.as("Inline error for %s", offendingFieldId)
			.contains(expectedErrorSubstring);
		assertThat(driver.findElements(By.cssSelector("div.form-group.has-error")))
			.as("Exactly one field group should be marked invalid")
			.hasSize(1);
		assertThat(this.db.findById(ownerId))
			.as("Owner id=%d must remain unchanged in MySQL", ownerId)
			.contains(original);
	}

	// ==================== UC03: ADD OWNER (BB-03-01 .. BB-03-15) ====================

	@Test
	@DisplayName("BB-03-01 Add owner with valid nominal values in all fields")
	void BB_03_01() {
		OwnerRow row = assertAddSucceeded(VD_FIRST, VD_LAST, VD_ADDR, VD_CITY, "0900000301");
		assertThat(row.firstName()).hasSize(5);
		assertThat(row.telephone()).hasSize(10);
		// Verify FR-03-10: green success alert auto-hides after ~3 seconds
		assertThat(wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("success-message")))).isTrue();
	}

	@Test
	@DisplayName("BB-03-02 Add owner with empty firstName (BVA min-1 = 0)")
	void BB_03_02() {
		assertAddRejectedSingleField("", VD_LAST, VD_ADDR, VD_CITY, VD_TEL, "firstName", ERR_BLANK);
		assertThat(driver.findElement(By.id("lastName")).getAttribute("value")).isEqualTo(VD_LAST);
	}

	@Test
	@DisplayName("BB-03-03 Add owner with 1-character firstName (BVA min = 1)")
	void BB_03_03() {
		OwnerRow row = assertAddSucceeded("K", VD_LAST, VD_ADDR, VD_CITY, "0900000303");
		assertThat(row.firstName()).hasSize(1);
	}

	@Test
	@DisplayName("BB-03-04 Add owner with 30-character firstName (BVA max = 30)")
	void BB_03_04() {
		OwnerRow row = assertAddSucceeded(TD_FN30, VD_LAST, VD_ADDR, VD_CITY, "0900000304");
		assertThat(row.firstName()).hasSize(30);
	}

	@Test
	@DisplayName("BB-03-05 Add owner with 31-character firstName (BVA max+1 = 31)")
	void BB_03_05() {
		assertAddRejectedSingleField(TD_FN31, VD_LAST, VD_ADDR, VD_CITY, VD_TEL, "firstName", ERR_SIZE_30);
		assertThat(driver.findElement(By.id("firstName")).getAttribute("value")).isEqualTo(TD_FN31);
	}

	@Test
	@DisplayName("BB-03-06 Add owner with empty address (BVA min-1 = 0)")
	void BB_03_06() {
		assertAddRejectedSingleField(VD_FIRST, VD_LAST, "", VD_CITY, VD_TEL, "address", ERR_BLANK);
		assertThat(driver.findElement(By.id("firstName")).getAttribute("value")).isEqualTo(VD_FIRST);
	}

	@Test
	@DisplayName("BB-03-07 Add owner with 1-character address (BVA min = 1)")
	void BB_03_07() {
		OwnerRow row = assertAddSucceeded(VD_FIRST, VD_LAST, "A", VD_CITY, "0900000307");
		assertThat(row.address()).hasSize(1);
	}

	@Test
	@DisplayName("BB-03-08 Add owner with 255-character address (BVA max = 255)")
	void BB_03_08() {
		OwnerRow row = assertAddSucceeded(VD_FIRST, VD_LAST, TD_AD255, VD_CITY, "0900000308");
		assertThat(row.address()).hasSize(255);
	}

	@Test
	@DisplayName("BB-03-09 Add owner with 256-character address (BVA max+1 = 256)")
	void BB_03_09() {
		assertAddRejectedSingleField(VD_FIRST, VD_LAST, TD_AD256, VD_CITY, VD_TEL, "address", ERR_SIZE_255);
	}

	@Test
	@DisplayName("BB-03-10 Add owner with 9-digit telephone (BVA min-1 = 9)")
	void BB_03_10() {
		assertAddRejectedSingleField(VD_FIRST, VD_LAST, VD_ADDR, VD_CITY, "091234567", "telephone", ERR_TEL_10);
	}

	@Test
	@DisplayName("BB-03-11 Add owner with 11-digit telephone (BVA max+1 = 11)")
	void BB_03_11() {
		assertAddRejectedSingleField(VD_FIRST, VD_LAST, VD_ADDR, VD_CITY, "09123456789", "telephone", ERR_TEL_10);
	}

	@Test
	@DisplayName("BB-03-12 Add owner with 10-character alphanumeric telephone")
	void BB_03_12() {
		assertAddRejectedSingleField(VD_FIRST, VD_LAST, VD_ADDR, VD_CITY, "09123abcde", "telephone", ERR_TEL_10);
	}

	@Test
	@DisplayName("BB-03-13 Add owner with leading/trailing spaces around 10-digit telephone")
	void BB_03_13() {
		assertAddRejectedSingleField(VD_FIRST, VD_LAST, VD_ADDR, VD_CITY, " 0912345678 ", "telephone", ERR_TEL_10);
	}

	@Test
	@DisplayName("BB-03-14 Add owner with whitespace-only telephone")
	void BB_03_14() {
		assertAddRejectedSingleField(VD_FIRST, VD_LAST, VD_ADDR, VD_CITY, "     ", "telephone", ERR_BLANK);
	}

	/**
	 * SRS FR-03-08: submitting an identical 5-field owner twice must be rejected with
	 * E-06. Known defect BUG-002: current SUT persists both duplicate records.
	 */
	@Test
	@DisplayName("BB-03-15 Duplicate owner creation must be rejected (FR-03-08 / BUG-002)")
	void BB_03_15() {
		String uniqueTel = "09" + String.format("%08d", System.currentTimeMillis() % 100_000_000L);
		assertAddSucceeded(VD_FIRST, VD_LAST, VD_ADDR, VD_CITY, uniqueTel);

		OwnerPage page = ownerPage();
		page.openFindOwnersAndClickAdd();
		page.fillOwnerForm(VD_FIRST, VD_LAST, VD_ADDR, VD_CITY, uniqueTel);
		page.submitForm();

		assertThat(page.isFormDisplayed())
			.as("Duplicate owner creation must stay on form and show E-06 (FR-03-08)")
			.isTrue();
		assertThat(driver.getPageSource()).contains(ERR_DUPLICATE);
		assertThat(this.db.countIdenticalOwners(VD_FIRST, VD_LAST, VD_ADDR, VD_CITY, uniqueTel))
			.as("Exactly one record should exist in MySQL (no duplicate row allowed)")
			.isEqualTo(1);
	}

	// ==================== UC04: EDIT OWNER (BB-04-01 .. BB-04-12) ====================

	@Test
	@DisplayName("BB-04-01 Submit edit form without modifying any field (FR-04-09)")
	void BB_04_01() {
		int ownerId = seedEditableOwner();
		OwnerRow before = this.db.findById(ownerId).orElseThrow();
		int totalBefore = this.db.allOwners().size();

		OwnerPage page = ownerPage();
		page.openOwnerDetails(ownerId);
		page.clickEditOwner();
		assertThat(driver.findElement(By.cssSelector("#add-owner-form button[type='submit']")).getText().trim())
			.isEqualTo("Update Owner");
		page.submitForm();

		assertThat(page.waitForSuccessMessage()).contains(MSG_UPDATED);
		assertThat(page.getCurrentUrl()).endsWith("/owners/" + ownerId);
		assertThat(this.db.allOwners()).hasSize(totalBefore);
		assertThat(this.db.findById(ownerId)).contains(before);
	}

	/**
	 * SRS FR-04-02: accessing /owners/9999/edit must return HTTP 404 Not Found. Known
	 * defect BUG-001: current SUT throws IllegalArgumentException and returns HTTP 500.
	 */
	@Test
	@DisplayName("BB-04-02 Non-existent ownerId on edit must return HTTP 404 (FR-04-02 / BUG-001)")
	void BB_04_02() {
		driver.get(baseUrl() + "/owners/9999/edit"); // render page in Chrome for failure screenshot
		HttpResponse<String> response = http().get("/owners/9999/edit");
		assertThat(response.statusCode())
			.as("GET /owners/9999/edit must return HTTP 404, not HTTP 500 (FR-04-02)")
			.isEqualTo(404);
	}

	@Test
	@DisplayName("BB-04-03 Edit owner with empty lastName (BVA min-1 = 0)")
	void BB_04_03() {
		int ownerId = seedEditableOwner();
		assertEditRejectedSingleField(ownerId, "lastName", "", ERR_BLANK);
	}

	@Test
	@DisplayName("BB-04-04 Edit only lastName to 1 character (BVA min = 1)")
	void BB_04_04() {
		int ownerId = seedEditableOwner();
		int totalBefore = this.db.allOwners().size();

		OwnerPage page = ownerPage();
		page.openOwnerDetails(ownerId);
		page.clickEditOwner();
		page.setLastName("N");
		page.submitForm();

		assertThat(page.waitForSuccessMessage()).contains(MSG_UPDATED);
		assertThat(page.getCurrentUrl()).endsWith("/owners/" + ownerId);
		assertThat(page.getDetailFullName()).isEqualTo(OW11_FIRST + " N");
		assertThat(this.db.allOwners()).hasSize(totalBefore);

		OwnerRow updated = this.db.findById(ownerId).orElseThrow();
		assertThat(updated.lastName()).isEqualTo("N").hasSize(1);
		assertThat(updated.firstName()).isEqualTo(OW11_FIRST);
		assertThat(updated.address()).isEqualTo(OW11_ADDR);
		assertThat(updated.city()).isEqualTo(OW11_CITY);
		assertThat(updated.telephone()).isEqualTo(OW11_TEL);
	}

	@Test
	@DisplayName("BB-04-05 Edit only lastName to 30 characters (BVA max = 30)")
	void BB_04_05() {
		int ownerId = seedEditableOwner();
		int totalBefore = this.db.allOwners().size();

		OwnerPage page = ownerPage();
		page.openOwnerDetails(ownerId);
		page.clickEditOwner();
		page.setLastName(TD_LN30);
		page.submitForm();

		assertThat(page.waitForSuccessMessage()).contains(MSG_UPDATED);
		assertThat(this.db.allOwners()).hasSize(totalBefore);

		OwnerRow updated = this.db.findById(ownerId).orElseThrow();
		assertThat(updated.lastName()).isEqualTo(TD_LN30).hasSize(30);
		assertThat(updated.firstName()).isEqualTo(OW11_FIRST);
	}

	@Test
	@DisplayName("BB-04-06 Edit only lastName to 31 characters (BVA max+1 = 31)")
	void BB_04_06() {
		int ownerId = seedEditableOwner();
		assertEditRejectedSingleField(ownerId, "lastName", TD_LN31, ERR_SIZE_30);
	}

	@Test
	@DisplayName("BB-04-07 Edit owner with empty city (BVA min-1 = 0)")
	void BB_04_07() {
		int ownerId = seedEditableOwner();
		assertEditRejectedSingleField(ownerId, "city", "", ERR_BLANK);
	}

	@Test
	@DisplayName("BB-04-08 Edit only city to 1 character (BVA min = 1)")
	void BB_04_08() {
		int ownerId = seedEditableOwner();
		int totalBefore = this.db.allOwners().size();

		OwnerPage page = ownerPage();
		page.openOwnerDetails(ownerId);
		page.clickEditOwner();
		page.setCity("H");
		page.submitForm();

		assertThat(page.waitForSuccessMessage()).contains(MSG_UPDATED);
		assertThat(page.getDetailCity()).isEqualTo("H");
		assertThat(this.db.allOwners()).hasSize(totalBefore);

		OwnerRow updated = this.db.findById(ownerId).orElseThrow();
		assertThat(updated.city()).isEqualTo("H").hasSize(1);
		assertThat(updated.lastName()).isEqualTo(OW11_LAST);
	}

	@Test
	@DisplayName("BB-04-09 Edit only city to 80 characters (BVA max = 80)")
	void BB_04_09() {
		int ownerId = seedEditableOwner();
		int totalBefore = this.db.allOwners().size();

		OwnerPage page = ownerPage();
		page.openOwnerDetails(ownerId);
		page.clickEditOwner();
		page.setCity(TD_CT80);
		page.submitForm();

		assertThat(page.waitForSuccessMessage()).contains(MSG_UPDATED);
		assertThat(this.db.allOwners()).hasSize(totalBefore);

		OwnerRow updated = this.db.findById(ownerId).orElseThrow();
		assertThat(updated.city()).isEqualTo(TD_CT80).hasSize(80);
	}

	@Test
	@DisplayName("BB-04-10 Edit only city to 81 characters (BVA max+1 = 81)")
	void BB_04_10() {
		int ownerId = seedEditableOwner();
		assertEditRejectedSingleField(ownerId, "city", TD_CT81, ERR_SIZE_80);
	}

	/**
	 * SRS FR-04-06: editing an owner so all 5 fields match another existing owner (ID 1,
	 * George Franklin) must be rejected with E-06. Known defect BUG-003: current SUT
	 * overwrites the record and creates a duplicate.
	 */
	@Test
	@DisplayName("BB-04-11 Editing owner into duplicate of another owner must be rejected (FR-04-06 / BUG-003)")
	void BB_04_11() {
		int ownerId = seedEditableOwner();
		OwnerRow original = this.db.findById(ownerId).orElseThrow();

		OwnerPage page = ownerPage();
		page.openOwnerDetails(ownerId);
		page.clickEditOwner();
		page.fillOwnerForm(OW1_FIRST, OW1_LAST, OW1_ADDR, OW1_CITY, OW1_TEL);
		page.submitForm();

		assertThat(page.isFormDisplayed())
			.as("Duplicate edit must stay on form and show E-06 (FR-04-06)")
			.isTrue();
		assertThat(driver.getPageSource()).contains(ERR_DUPLICATE);
		assertThat(this.db.findById(ownerId))
			.as("Edited owner record must remain unchanged in MySQL")
			.contains(original);
		assertThat(this.db.countIdenticalOwners(OW1_FIRST, OW1_LAST, OW1_ADDR, OW1_CITY, OW1_TEL))
			.as("No duplicate George Franklin row should exist")
			.isEqualTo(1);
	}

	@Test
	@DisplayName("BB-04-12 Non-numeric ownerId on edit returns HTTP 400 or 404, not 500 (FR-04-03)")
	void BB_04_12() {
		HttpResponse<String> response = http().get("/owners/abc/edit");
		assertThat(response.statusCode())
			.as("GET /owners/abc/edit must return HTTP 400 or 404, never HTTP 500 (FR-04-03)")
			.isIn(400, 404);
	}

}
