package org.springframework.samples.petclinic.selenium.khanhvu;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object Model encapsulating Spring PetClinic Owner pages:
 * Find Owners, Add/Edit Owner Form (createOrUpdateOwnerForm.html),
 * and Owner Details (ownerDetails.html).
 *
 * @author Khanh Vu
 */
public class OwnerPage {

	private static final Duration DEFAULT_WAIT = Duration.ofSeconds(5);

	private final WebDriver driver;

	private final WebDriverWait wait;

	private final String baseUrl;

	// Locators â€” Find Owners page
	private final By addOwnerLink = By.cssSelector("a[href='/owners/new']");

	// Locators â€” Create / Update Owner form (createOrUpdateOwnerForm.html & inputField.html)
	private final By ownerForm = By.id("add-owner-form");

	private final By firstNameInput = By.id("firstName");

	private final By lastNameInput = By.id("lastName");

	private final By addressInput = By.id("address");

	private final By cityInput = By.id("city");

	private final By telephoneInput = By.id("telephone");

	private final By submitButton = By.cssSelector("#add-owner-form button[type='submit']");

	private final By inlineErrors = By.cssSelector("span.help-inline");

	// Locators â€” Owner Details page (ownerDetails.html)
	private final By successMessage = By.id("success-message");

	private final By editOwnerLink = By.linkText("Edit Owner");

	private final By detailNameCell = By.xpath("(//table[contains(@class,'table-striped')])[1]//tr[1]/td");

	private final By detailAddressCell = By.xpath("(//table[contains(@class,'table-striped')])[1]//tr[2]/td");

	private final By detailCityCell = By.xpath("(//table[contains(@class,'table-striped')])[1]//tr[3]/td");

	private final By detailTelephoneCell = By.xpath("(//table[contains(@class,'table-striped')])[1]//tr[4]/td");

	public OwnerPage(WebDriver driver, String baseUrl) {
		this.driver = driver;
		this.baseUrl = baseUrl;
		this.wait = new WebDriverWait(driver, DEFAULT_WAIT);
	}

	public void openFindOwnersAndClickAdd() {
		this.driver.get(this.baseUrl + "/owners/find");
		this.wait.until(ExpectedConditions.elementToBeClickable(this.addOwnerLink)).click();
		this.wait.until(ExpectedConditions.visibilityOfElementLocated(this.ownerForm));
	}

	public void openAddOwnerForm() {
		this.driver.get(this.baseUrl + "/owners/new");
		this.wait.until(ExpectedConditions.visibilityOfElementLocated(this.ownerForm));
	}

	public void openOwnerDetails(int ownerId) {
		this.driver.get(this.baseUrl + "/owners/" + ownerId);
		this.wait.until(ExpectedConditions.visibilityOfElementLocated(this.editOwnerLink));
	}

	public void clickEditOwner() {
		this.wait.until(ExpectedConditions.elementToBeClickable(this.editOwnerLink)).click();
		this.wait.until(ExpectedConditions.visibilityOfElementLocated(this.ownerForm));
	}

	public void fillOwnerForm(String firstName, String lastName, String address, String city, String telephone) {
		setInputValue(this.firstNameInput, firstName);
		setInputValue(this.lastNameInput, lastName);
		setInputValue(this.addressInput, address);
		setInputValue(this.cityInput, city);
		setInputValue(this.telephoneInput, telephone);
	}

	public void setFirstName(String value) {
		setInputValue(this.firstNameInput, value);
	}

	public void setLastName(String value) {
		setInputValue(this.lastNameInput, value);
	}

	public void setAddress(String value) {
		setInputValue(this.addressInput, value);
	}

	public void setCity(String value) {
		setInputValue(this.cityInput, value);
	}

	public void setTelephone(String value) {
		setInputValue(this.telephoneInput, value);
	}

	public void submitForm() {
		this.wait.until(ExpectedConditions.elementToBeClickable(this.submitButton)).click();
	}

	/**
	 * Immediately captures the green success banner on ownerDetails.html before the
	 * 3-second JavaScript setTimeout hides it (display: none).
	 */
	public String waitForSuccessMessage() {
		WebElement alert = this.wait.until(ExpectedConditions.visibilityOfElementLocated(this.successMessage));
		return alert.getText().trim();
	}

	public String getFieldError(String fieldId) {
		By fieldErrorLocator = By.xpath(
				"//input[@id='" + fieldId + "']/ancestor::div[contains(@class,'form-group')]//span[contains(@class,'help-inline')]");
		WebElement errorSpan = this.wait.until(ExpectedConditions.visibilityOfElementLocated(fieldErrorLocator));
		return errorSpan.getText().trim();
	}

	public List<String> getAllInlineErrors() {
		this.wait.until(ExpectedConditions.presenceOfElementLocated(this.inlineErrors));
		return this.driver.findElements(this.inlineErrors)
			.stream()
			.map(e -> e.getText().trim())
			.filter(s -> !s.isEmpty())
			.collect(Collectors.toList());
	}

	public boolean isFormDisplayed() {
		return !this.driver.findElements(this.ownerForm).isEmpty();
	}

	public String getCurrentUrl() {
		String url = this.driver.getCurrentUrl();
		return url == null ? "" : url.replaceFirst(";jsessionid=[^?#]*", "");
	}

	public String getDetailFullName() {
		return this.wait.until(ExpectedConditions.visibilityOfElementLocated(this.detailNameCell)).getText().trim();
	}

	public String getDetailAddress() {
		return this.wait.until(ExpectedConditions.visibilityOfElementLocated(this.detailAddressCell)).getText().trim();
	}

	public String getDetailCity() {
		return this.wait.until(ExpectedConditions.visibilityOfElementLocated(this.detailCityCell)).getText().trim();
	}

	public String getDetailTelephone() {
		return this.wait.until(ExpectedConditions.visibilityOfElementLocated(this.detailTelephoneCell)).getText().trim();
	}

	private void setInputValue(By locator, String value) {
		WebElement element = this.wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		element.clear();
		if (value != null && !value.isEmpty()) {
			element.sendKeys(value);
		}
	}

}
