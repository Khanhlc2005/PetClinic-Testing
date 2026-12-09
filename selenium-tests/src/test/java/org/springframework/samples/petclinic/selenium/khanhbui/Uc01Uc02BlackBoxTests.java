package org.springframework.samples.petclinic.selenium.khanhbui;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Kiểm thử hộp đen cho UC01 (tìm chủ nuôi) và UC02 (xem chi tiết chủ nuôi). Kết quả mong
 * đợi lấy từ yêu cầu hợp lý của người dùng, không chép từ hành vi hiện tại của code.
 */
class Uc01Uc02BlackBoxTests extends OwnerBaseTest {

	private static final String NOT_FOUND = "has not been found";

	/** Mở trang tìm chủ nuôi. */
	private FindOwnersPage find() {
		return new FindOwnersPage(driver, wait).open();
	}

	/** Mở trang danh sách chủ nuôi với chuỗi query cho trước (ví dụ "?page=2"). */
	private OwnersListPage list(String query) {
		return OwnersListPage.open(driver, wait, query);
	}

	/** Gửi GET, kiểm tra là redirect (302) và trả về địa chỉ chuyển đến (header Location). */
	private String location(String path) {
		HttpResponse<String> r = OwnerHttp.get(path);
		assertThat(r.statusCode()).isEqualTo(302);
		return r.headers().firstValue("Location").orElse("");
	}

	// ---------- UC01: Tìm chủ nuôi ----------

	/** Bảng quyết định (1 kết quả): tìm "Franklin" thì chuyển thẳng đến /owners/1. */
	@Test
	@DisplayName("BB-01-01 one result goes straight to details")
	void BB_01_01() {
		find().search("Franklin");
		assertThat(driver.getCurrentUrl()).endsWith("/owners/1");
		assertThat(new OwnerDetailsPage(driver, wait).name()).isEqualTo("George Franklin");
	}

	/** Bảng quyết định (nhiều kết quả): tìm "Davis" thì hiện 2 dòng, không có phân trang. */
	@Test
	@DisplayName("BB-01-02 several results show a list without pagination")
	void BB_01_02() {
		find().search("Davis");
		OwnersListPage list = new OwnersListPage(driver, wait);
		assertThat(list.rowCount()).isEqualTo(2);
		assertThat(list.hasPagination()).isFalse();
	}

	/** Bảng quyết định (0 kết quả): tìm "Zzzz" thì ở lại trang tìm và hiện lỗi. */
	@Test
	@DisplayName("BB-01-03 no result shows an error under the field")
	void BB_01_03() {
		FindOwnersPage find = find();
		find.search("Zzzz");
		assertThat(find.errorText()).contains(NOT_FOUND);
	}

	/** Phân vùng (ô trống): trang 1 có 5 dòng và có phân trang từ 2 trang trở lên. */
	@Test
	@DisplayName("BB-01-04 empty field lists page 1 with pagination")
	void BB_01_04() {
		find().search("");
		OwnersListPage list = new OwnersListPage(driver, wait);
		assertThat(list.rowCount()).isEqualTo(5);
		assertThat(list.hasPagination()).isTrue();
		assertThat(list.hasPageLink(2)).isTrue();
	}

	/** Phân vùng (khoảng trắng): chỉ nhập khoảng trắng thì kết quả giống ô trống. */
	@Test
	@DisplayName("BB-01-05 blank field behaves like an empty field")
	void BB_01_05() {
		find().search("   ");
		OwnersListPage list = new OwnersListPage(driver, wait);
		assertThat(list.rowCount()).isEqualTo(5);
		assertThat(list.hasPagination()).isTrue();
		assertThat(list.hasPageLink(2)).isTrue();
	}

	/** Phân vùng (phần đầu họ): "Es" tìm ra Escobito và Estaban. */
	@Test
	@DisplayName("BB-01-06 prefix of a last name")
	void BB_01_06() {
		find().search("Es");
		assertThat(new OwnersListPage(driver, wait).names()).containsExactlyInAnyOrder("Maria Escobito",
				"Carlos Estaban");
	}

	/** Phân vùng (khác hoa thường): "franklin" vẫn tìm ra Franklin. */
	@Test
	@DisplayName("BB-01-07 search is case insensitive")
	void BB_01_07() {
		find().search("franklin");
		assertThat(driver.getCurrentUrl()).endsWith("/owners/1");
	}

	/** Phân vùng (khoảng trắng thừa): "Franklin " (có dấu cách cuối) vẫn tìm ra Franklin. */
	@Test
	@DisplayName("BB-01-08 trailing space is ignored")
	void BB_01_08() {
		find().search("Franklin ");
		assertThat(driver.getCurrentUrl()).endsWith("/owners/1");
	}

	/** Số trang hợp lệ: trang 2 hiện các chủ nuôi khác với trang 1. */
	@Test
	@DisplayName("BB-01-09 page 2 shows the next owners")
	void BB_01_09() {
		List<String> page1 = list("?page=1").names();
		OwnersListPage page2 = list("?page=2");
		assertThat(driver.getCurrentUrl()).endsWith("page=2");
		assertThat(page2.names()).isNotEmpty().doesNotContainAnyElementsOf(page1);
	}

	/** Biên số trang: page=0 chuyển về trang 1. */
	@Test
	@DisplayName("BB-01-10 page=0 goes back to page 1")
	void BB_01_10() {
		assertThat(location("/owners?page=0")).endsWith("/owners?page=1");
	}

	/** Biên số trang: page=-1 chuyển về trang 1. */
	@Test
	@DisplayName("BB-01-11 page=-1 goes back to page 1")
	void BB_01_11() {
		assertThat(location("/owners?page=-1")).endsWith("/owners?page=1");
	}

	/** Biên số trang: page=999 (vượt trang cuối) chuyển về trang 1. */
	@Test
	@DisplayName("BB-01-12 page beyond the last goes back to page 1")
	void BB_01_12() {
		assertThat(location("/owners?page=999")).endsWith("/owners?page=1");
	}

	/** Số trang sai định dạng: page=abc không được trả 500 (chấp nhận 400 hoặc redirect). */
	@Test
	@DisplayName("BB-01-13 malformed page is not a server error")
	void BB_01_13() {
		assertThat(OwnerHttp.get("/owners?page=abc").statusCode()).isIn(302, 400);
	}

	/** Giá trị biên: đúng 5 chủ nuôi cùng tiền tố thì vừa 1 trang, không phân trang. */
	@Test
	@DisplayName("BB-01-14 5 owners fit in one page")
	void BB_01_14() {
		String prefix = OwnerHttp.uniquePrefix();
		OwnerHttp.createOwners(prefix, 5);
		find().search(prefix);
		OwnersListPage list = new OwnersListPage(driver, wait);
		assertThat(list.rowCount()).isEqualTo(5);
		assertThat(list.hasPagination()).isFalse();
	}

	/** Giá trị biên: 6 chủ nuôi cùng tiền tố thì cần 2 trang, trang 1 có 5 dòng. */
	@Test
	@DisplayName("BB-01-15 6 owners need 2 pages")
	void BB_01_15() {
		String prefix = OwnerHttp.uniquePrefix();
		OwnerHttp.createOwners(prefix, 6);
		find().search(prefix);
		OwnersListPage list = new OwnersListPage(driver, wait);
		assertThat(list.rowCount()).isEqualTo(5);
		assertThat(list.hasPageLink(2)).isTrue();
		assertThat(list.hasPageLink(3)).isFalse();
	}

	/**
	 * Giữ điều kiện tìm: tìm tiền tố có 6 chủ nuôi rồi bấm sang trang 2, trang 2 chỉ được
	 * có 1 chủ nuôi của tiền tố đó. (Nghi lỗi: liên kết trang chỉ có ?page=2, mất lastName.)
	 */
	@Test
	@DisplayName("BB-01-16 paging keeps the search condition")
	void BB_01_16() {
		String prefix = OwnerHttp.uniquePrefix();
		OwnerHttp.createOwners(prefix, 6);
		find().search(prefix);
		OwnersListPage page2 = new OwnersListPage(driver, wait).goToPage(2);
		assertThat(page2.rowCount()).isEqualTo(1);
		assertThat(page2.names()).allMatch(n -> n.contains(prefix));
	}

	/** An toàn dữ liệu nhập: chuỗi SQL injection chỉ được coi là "không tìm thấy". */
	@Test
	@DisplayName("BB-01-17 SQL injection text is just not found")
	void BB_01_17() {
		FindOwnersPage find = find();
		find.search("' OR '1'='1");
		assertThat(find.errorText()).contains(NOT_FOUND);
	}

	// ---------- UC02: Xem chi tiết chủ nuôi ----------

	/** Phân vùng (dữ liệu hợp lệ): /owners/1 hiện đúng thông tin chủ nuôi và thú Leo. */
	@Test
	@DisplayName("BB-02-01 valid owner shows all fields and the pet")
	void BB_02_01() {
		OwnerDetailsPage page = OwnerDetailsPage.open(driver, wait, 1);
		assertThat(page.name()).isEqualTo("George Franklin");
		assertThat(page.address()).isEqualTo("110 W. Liberty St.");
		assertThat(page.city()).isEqualTo("Madison");
		assertThat(page.telephone()).isEqualTo("6085551023");
		assertThat(page.petNames()).containsExactly("Leo");
	}

	/** Phân vùng (nhiều thú): /owners/3 hiện cả Rosy và Jewel. */
	@Test
	@DisplayName("BB-02-02 owner with several pets")
	void BB_02_02() {
		assertThat(OwnerDetailsPage.open(driver, wait, 3).petNames()).containsExactlyInAnyOrder("Rosy", "Jewel");
	}

	/** Phân vùng (có lịch khám): /owners/6 hiện đúng ngày và mô tả lịch khám của từng thú. */
	@Test
	@DisplayName("BB-02-03 pets show their visits")
	void BB_02_03() {
		OwnerDetailsPage page = OwnerDetailsPage.open(driver, wait, 6);
		assertThat(page.petNames()).containsExactlyInAnyOrder("Samantha", "Max");
		assertThat(page.petText("Samantha")).contains("2010-03-04", "rabies shot", "2008-09-04", "spayed");
		assertThat(page.petText("Max")).contains("2011-03-04", "rabies shot", "2009-06-04", "neutered");
	}

	/** Phân vùng (không có thú): chủ nuôi mới tạo hiện thông tin, phần thú trống, không lỗi. */
	@Test
	@DisplayName("BB-02-04 owner without pets")
	void BB_02_04() {
		String prefix = OwnerHttp.uniquePrefix();
		int id = OwnerHttp.createOwner("Nopet", prefix + "A");
		OwnerDetailsPage page = OwnerDetailsPage.open(driver, wait, id);
		assertThat(page.name()).isEqualTo("Nopet " + prefix + "A");
		assertThat(page.pets()).isEmpty();
	}

	/** Giá trị biên (id không tồn tại): /owners/9999 phải trả mã 404. (Nghi lỗi: trả 500.) */
	@Test
	@DisplayName("BB-02-05 unknown id returns 404")
	void BB_02_05() {
		driver.get(OwnerHttp.BASE_URL + "/owners/9999"); // để có ảnh chụp khi test lỗi
		assertThat(OwnerHttp.get("/owners/9999").statusCode()).isEqualTo(404);
	}

	/** Giá trị biên (id nhỏ nhất): /owners/0 phải trả mã 404, giống BB-02-05. */
	@Test
	@DisplayName("BB-02-06 id 0 returns 404")
	void BB_02_06() {
		driver.get(OwnerHttp.BASE_URL + "/owners/0"); // để có ảnh chụp khi test lỗi
		assertThat(OwnerHttp.get("/owners/0").statusCode()).isEqualTo(404);
	}

	/** ID sai định dạng: /owners/abc không được trả 500 (chấp nhận 400 hoặc 404). */
	@Test
	@DisplayName("BB-02-07 malformed id is not a server error")
	void BB_02_07() {
		assertThat(OwnerHttp.get("/owners/abc").statusCode()).isIn(400, 404);
	}

}
