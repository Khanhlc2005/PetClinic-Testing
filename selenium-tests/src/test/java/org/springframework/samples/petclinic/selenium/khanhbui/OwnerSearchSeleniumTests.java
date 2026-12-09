package org.springframework.samples.petclinic.selenium.khanhbui;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kịch bản giao diện (Selenium) cho UC01 tìm chủ nuôi. Mọi bước chờ đều dùng explicit
 * wait (WebDriverWait), không dùng Thread.sleep.
 */
class OwnerSearchSeleniumTests extends OwnerBaseTest {

	/** Mở trang tìm chủ nuôi. */
	private FindOwnersPage find() {
		return new FindOwnersPage(driver, wait).open();
	}

	/** Tìm "Zzzz" (không có chủ nuôi nào) thì hiện thông báo không tìm thấy. */
	@Test
	@DisplayName("AT-01-01 unknown last name shows a not-found message")
	void AT_01_01() {
		FindOwnersPage find = find();
		find.search("Zzzz");
		assertThat(find.errorText()).contains("has not been found");
	}

	/** Tìm "Franklin" thì chuyển đến trang chi tiết của George Franklin. */
	@Test
	@DisplayName("AT-01-02 Franklin opens George Franklin's details")
	void AT_01_02() {
		find().search("Franklin");
		assertThat(driver.getCurrentUrl()).endsWith("/owners/1");
		assertThat(new OwnerDetailsPage(driver, wait).name()).isEqualTo("George Franklin");
	}

	/** Tìm "Davis" thì hiện danh sách 2 chủ nuôi: Betty và Harold. */
	@Test
	@DisplayName("AT-01-03 Davis lists two owners")
	void AT_01_03() {
		find().search("Davis");
		assertThat(new OwnersListPage(driver, wait).names()).containsExactlyInAnyOrder("Betty Davis", "Harold Davis");
	}

	/**
	 * Tạo 6 chủ nuôi cùng tiền tố, tìm tiền tố đó: trang 1 có 5 dòng, bấm sang trang 2 thì
	 * có đúng 1 dòng của tiền tố đó.
	 */
	@Test
	@DisplayName("AT-01-04 six owners with one prefix: page 1 has 5, page 2 has 1")
	void AT_01_04() {
		String prefix = OwnerHttp.uniquePrefix();
		OwnerHttp.createOwners(prefix, 6);
		find().search(prefix);
		OwnersListPage page1 = new OwnersListPage(driver, wait);
		assertThat(page1.rowCount()).isEqualTo(5);
		OwnersListPage page2 = page1.goToPage(2);
		assertThat(page2.names()).hasSize(1).allMatch(n -> n.contains(prefix));
	}

	/** Từ danh sách Davis bấm tên "Harold Davis" thì mở đúng trang chi tiết của người đó. */
	@Test
	@DisplayName("AT-01-05 clicking a name opens the matching details page")
	void AT_01_05() {
		find().search("Davis");
		new OwnersListPage(driver, wait).clickOwner("Harold Davis");
		assertThat(new OwnerDetailsPage(driver, wait).name()).isEqualTo("Harold Davis");
		assertThat(driver.getCurrentUrl()).endsWith("/owners/4");
	}

	/** Để trống ô tìm rồi bấm Find Owner thì hiện danh sách tất cả, trang 1 có 5 dòng. */
	@Test
	@DisplayName("AT-01-06 empty search lists all owners, 5 on page 1")
	void AT_01_06() {
		find().search("");
		assertThat(new OwnersListPage(driver, wait).rowCount()).isEqualTo(5);
	}

}
