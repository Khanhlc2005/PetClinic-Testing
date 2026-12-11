package org.springframework.samples.petclinic.selenium.trung;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.samples.petclinic.selenium.trung.TrungHttp.Resp;

/**
 * Kiểm thử hộp đen cho UC07 (thêm lịch khám) và UC08 (xem danh sách bác sĩ). Tất cả đều
 * gửi yêu cầu HTTP trực tiếp (không đi qua ô nhập của trình duyệt, vốn có thể chặn ngày
 * sai), để kiểm tra phía server. Kết quả mong đợi lấy từ SRS (docs/trung/01-srs-uc07-uc08.md),
 * không chép từ hành vi hiện tại của code.
 *
 * Khi test lỗi, ảnh minh chứng được tạo bằng cách hiển thị phản hồi cuối cùng (kèm mã
 * trạng thái) trong Chrome, lưu ở docs/trung/screenshots/<tên test>.png.
 */
class Uc07Uc08BlackBoxTests {

	private static final String FUTURE_ERROR = "Visit date must be in the future";

	private static String prefix;

	/** Chủ nuôi và thú dùng chung cho các test thêm lịch khám (tạo mới, không đụng dữ liệu mẫu). */
	private static int ownerId;

	private static int petId;

	private static final LocalDate TODAY = LocalDate.now();

	@RegisterExtension
	final AfterTestExecutionCallback evidence = this::saveEvidenceIfFailed;

	@BeforeAll
	static void createData() {
		prefix = TrungHttp.uniquePrefix();
		ownerId = TrungHttp.createOwner("Visit", prefix + "Owner");
		petId = TrungHttp.createPet(ownerId, prefix + "Pet", "dog");
	}

	// ---------- Hàm hỗ trợ ----------

	/** Trang chi tiết của chủ nuôi dùng chung (nơi hiện các lịch khám của thú). */
	private String details() {
		return TrungHttp.get("/owners/" + ownerId).body();
	}

	/** Gửi lịch khám cho thú dùng chung. */
	private Resp visit(String date, String description) {
		return TrungHttp.postVisit(ownerId, petId, date, description);
	}

	/** Chuỗi gồm đúng {@code length} ký tự bắt đầu bằng nhãn duy nhất. */
	private String text(String label, int length) {
		String s = prefix + label;
		return s + "x".repeat(length - s.length());
	}

	/** Khẳng định yêu cầu bị từ chối: form hiện lại (200), có lỗi ở trường, không lưu mô tả. */
	private void assertRejected(Resp r, String field, String savedDescription) {
		assertThat(r.status()).as("status").isEqualTo(200);
		assertThat(TrungHttp.fieldError(r.body(), field)).as("error on " + field).isNotNull();
		assertThat(details()).as("owner page").doesNotContain(savedDescription);
	}

	/** Khẳng định redirect về trang chủ nuôi (chấp nhận hậu tố ;jsessionid do client không giữ cookie). */
	private void assertRedirectToOwner(Resp r) {
		assertThat(r.location()).matches(".*/owners/" + ownerId + "(;jsessionid=\\w+)?$");
	}

	/** Khẳng định yêu cầu thành công: redirect về trang chủ nuôi và lịch khám hiện ở đó. */
	private void assertAccepted(Resp r, String date, String description) {
		assertThat(r.status()).as("status").isEqualTo(302);
		assertRedirectToOwner(r);
		assertThat(details()).contains(date).contains(description);
	}

	// ---------- UC07: giá trị biên của ngày khám ----------

	/** GTB ngày: hôm qua bị từ chối với thông báo "must be in the future". */
	@Test
	@DisplayName("BB-07-01 yesterday is rejected")
	void BB_07_01() {
		String d = prefix + "-01";
		Resp r = visit(TODAY.minusDays(1).toString(), d);
		assertRejected(r, "date", d);
		assertThat(TrungHttp.fieldError(r.body(), "date")).isEqualTo(FUTURE_ERROR);
	}

	/** GTB ngày: hôm nay bị từ chối (ngày khám phải sau hôm nay). */
	@Test
	@DisplayName("BB-07-02 today is rejected")
	void BB_07_02() {
		String d = prefix + "-02";
		Resp r = visit(TODAY.toString(), d);
		assertRejected(r, "date", d);
		assertThat(TrungHttp.fieldError(r.body(), "date")).isEqualTo(FUTURE_ERROR);
	}

	/** GTB ngày: ngày mai được chấp nhận. */
	@Test
	@DisplayName("BB-07-03 tomorrow is accepted")
	void BB_07_03() {
		String d = prefix + "-03";
		assertAccepted(visit(TODAY.plusDays(1).toString(), d), TODAY.plusDays(1).toString(), d);
	}

	/** PVTĐ ngày: một ngày rất xa trong tương lai vẫn được chấp nhận. */
	@Test
	@DisplayName("BB-07-04 far future date is accepted")
	void BB_07_04() {
		String d = prefix + "-04";
		assertAccepted(visit("2999-12-31", d), "2999-12-31", d);
	}

	/** PVTĐ ngày (không hợp lệ): để trống ngày phải bị từ chối (FR-07-02). */
	@Test
	@DisplayName("BB-07-05 empty date is rejected")
	void BB_07_05() {
		String d = prefix + "-05";
		assertRejected(visit("", d), "date", d);
	}

	/** PVTĐ ngày (không hợp lệ): ngày không tồn tại 2026-13-45, form báo lỗi, không lỗi 500. */
	@Test
	@DisplayName("BB-07-06 impossible date is rejected without server error")
	void BB_07_06() {
		String d = prefix + "-06";
		assertRejected(visit("2026-13-45", d), "date", d);
	}

	/** PVTĐ ngày (không hợp lệ): chuỗi không phải ngày, form báo lỗi, không lỗi 500. */
	@Test
	@DisplayName("BB-07-07 non-date text is rejected without server error")
	void BB_07_07() {
		String d = prefix + "-07";
		assertRejected(visit("abc", d), "date", d);
	}

	// ---------- UC07: giá trị biên của mô tả ----------

	/** GTB mô tả: 0 ký tự bị từ chối. */
	@Test
	@DisplayName("BB-07-08 empty description is rejected")
	void BB_07_08() {
		Resp r = visit(TODAY.plusDays(1).toString(), "");
		assertThat(r.status()).isEqualTo(200);
		assertThat(TrungHttp.fieldError(r.body(), "description")).isNotNull();
	}

	/** PVTĐ mô tả: chỉ khoảng trắng bị từ chối. */
	@Test
	@DisplayName("BB-07-09 whitespace-only description is rejected")
	void BB_07_09() {
		Resp r = visit(TODAY.plusDays(1).toString(), "     ");
		assertThat(r.status()).isEqualTo(200);
		assertThat(TrungHttp.fieldError(r.body(), "description")).isNotNull();
	}

	/** GTB mô tả: 1 ký tự được chấp nhận. */
	@Test
	@DisplayName("BB-07-10 one-character description is accepted")
	void BB_07_10() {
		Resp r = visit(TODAY.plusDays(2).toString(), "Q");
		assertThat(r.status()).isEqualTo(302);
		assertRedirectToOwner(r);
	}

	/** GTB mô tả: 255 ký tự được chấp nhận và hiện đủ 255 ký tự. */
	@Test
	@DisplayName("BB-07-11 255-character description is accepted")
	void BB_07_11() {
		String d = text("-11", 255);
		assertAccepted(visit(TODAY.plusDays(1).toString(), d), TODAY.plusDays(1).toString(), d);
	}

	/** GTB mô tả: 256 ký tự bị từ chối, form báo lỗi, không lỗi 500. */
	@Test
	@DisplayName("BB-07-12 256-character description is rejected")
	void BB_07_12() {
		String d = text("-12", 256);
		assertRejected(visit(TODAY.plusDays(1).toString(), d), "description", d);
	}

	// ---------- UC07: định danh, nội dung, an toàn ----------

	/** Chủ nuôi không tồn tại: mở form trả 404 (FR-07-09). */
	@Test
	@DisplayName("BB-07-13 form for a missing owner returns 404")
	void BB_07_13() {
		assertThat(TrungHttp.get("/owners/9999/pets/1/visits/new").status()).isEqualTo(404);
	}

	/** Thú không tồn tại: mở form trả 404. */
	@Test
	@DisplayName("BB-07-14 form for a missing pet returns 404")
	void BB_07_14() {
		assertThat(TrungHttp.get("/owners/" + ownerId + "/pets/99999/visits/new").status()).isEqualTo(404);
	}

	/** Thú có thật nhưng thuộc chủ nuôi khác (thú 7 thuộc chủ nuôi 6) trả 404. */
	@Test
	@DisplayName("BB-07-15 pet that belongs to another owner returns 404")
	void BB_07_15() {
		assertThat(TrungHttp.get("/owners/1/pets/7/visits/new").status()).isEqualTo(404);
	}

	/** Gửi lịch khám hợp lệ cho chủ nuôi không tồn tại trả 404 (kiểm tra phía server). */
	@Test
	@DisplayName("BB-07-16 posting a visit for a missing owner returns 404")
	void BB_07_16() {
		Resp r = TrungHttp.postVisit(9999, 1, TODAY.plusDays(1).toString(), prefix + "-16");
		assertThat(r.status()).isEqualTo(404);
	}

	/** Form hiện thông tin thú, ngày mặc định là ngày mai với min = ngày mai, ô mô tả rỗng (FR-07-01). */
	@Test
	@DisplayName("BB-07-17 form shows pet data and tomorrow as default date")
	void BB_07_17() {
		String html = TrungHttp.get("/owners/" + ownerId + "/pets/" + petId + "/visits/new").body();
		String tomorrow = TODAY.plusDays(1).toString();
		assertThat(html).contains(prefix + "Pet").contains(prefix + "Owner").contains("2020-01-01");
		assertThat(html).contains("min=\"" + tomorrow + "\"").contains("value=\"" + tomorrow + "\"");
	}

	/**
	 * Bảng "Previous Visits" của form hiện lịch khám có sẵn của thú 7 (FR-07-01,
	 * FR-07-08). Chỉ kiểm tra mô tả vì ngày trong dữ liệu mẫu H2 khác MySQL.
	 */
	@Test
	@DisplayName("BB-07-18 form lists the previous visits of the pet")
	void BB_07_18() {
		String html = TrungHttp.get("/owners/6/pets/7/visits/new").body();
		assertThat(html).contains("rabies shot").contains("spayed");
	}

	/** Khi bị từ chối, các giá trị đã nhập vẫn còn trong form và không lưu gì (FR-07-10). */
	@Test
	@DisplayName("BB-07-19 entered values stay in the form after a rejection")
	void BB_07_19() {
		String d = prefix + "-19";
		Resp r = visit(TODAY.minusDays(3).toString(), d);
		assertThat(r.status()).isEqualTo(200);
		assertThat(r.body()).contains("value=\"" + d + "\"").contains("value=\"" + TODAY.minusDays(3) + "\"");
		assertThat(details()).doesNotContain(d);
	}

	/**
	 * Chỉ ngày và mô tả được đọc từ yêu cầu: tham số id=1 bị bỏ qua nên lịch khám số 1
	 * (của thú 7, chủ nuôi 6) không bị ghi đè; trang chủ nuôi 6 không đổi (FR-07-11).
	 */
	@Test
	@DisplayName("BB-07-20 extra id field is ignored")
	void BB_07_20() {
		String d = prefix + "-20";
		String ownerSixBefore = TrungHttp.get("/owners/6").body();
		Map<String, String> f = new LinkedHashMap<>();
		f.put("id", "1");
		f.put("date", TODAY.plusDays(1).toString());
		f.put("description", d);
		Resp r = TrungHttp.post("/owners/" + ownerId + "/pets/" + petId + "/visits/new", f);
		assertThat(r.status()).isEqualTo(302);
		assertThat(details()).contains(d);
		assertThat(TrungHttp.get("/owners/6").body()).isEqualTo(ownerSixBefore).doesNotContain(d);
	}

	/** Mô tả chứa thẻ script được hiển thị dạng văn bản (đã escape), không chèn được mã. */
	@Test
	@DisplayName("BB-07-21 script in description is escaped")
	void BB_07_21() {
		String d = "<script>window.__trg=1</script>" + prefix;
		assertThat(visit(TODAY.plusDays(1).toString(), d).status()).isEqualTo(302);
		String html = details();
		assertThat(html).doesNotContain("<script>window.__trg=1</script>");
		assertThat(html).contains("&lt;script&gt;window.__trg=1&lt;/script&gt;" + prefix);
	}

	// ---------- UC08: phân trang ----------

	/** Không có tham số page: hiện trang 1 với 5 bác sĩ đúng thứ tự dữ liệu mẫu (FR-08-01). */
	@Test
	@DisplayName("BB-08-01 default page shows the first 5 vets")
	void BB_08_01() {
		Resp r = TrungHttp.get("/vets.html");
		assertThat(r.status()).isEqualTo(200);
		List<String> rows = TrungHttp.vetRows(r.body());
		assertThat(rows).hasSize(5);
		assertThat(rows.get(0)).startsWith("James Carter");
		assertThat(rows.get(4)).startsWith("Henry Stevens");
	}

	/** page=2 là trang cuối: hiện đúng 1 bác sĩ (Sharon Jenkins), 6 bác sĩ chia 5 + 1. */
	@Test
	@DisplayName("BB-08-02 last page shows the remaining vet")
	void BB_08_02() {
		Resp r = TrungHttp.get("/vets.html?page=2");
		assertThat(r.status()).isEqualTo(200);
		assertThat(TrungHttp.vetRows(r.body())).containsExactly("Sharon Jenkins | none");
	}

	/** GTB: page=0 chuyển về trang 1 (FR-08-04). */
	@Test
	@DisplayName("BB-08-03 page 0 redirects to page 1")
	void BB_08_03() {
		Resp r = TrungHttp.get("/vets.html?page=0");
		assertThat(r.status()).isEqualTo(302);
		assertThat(r.location()).endsWith("/vets.html?page=1");
	}

	/** GTB: page=-1 chuyển về trang 1. */
	@Test
	@DisplayName("BB-08-04 negative page redirects to page 1")
	void BB_08_04() {
		Resp r = TrungHttp.get("/vets.html?page=-1");
		assertThat(r.status()).isEqualTo(302);
		assertThat(r.location()).endsWith("/vets.html?page=1");
	}

	/** GTB: trang cuối + 1 (page=3) chuyển về trang 1. */
	@Test
	@DisplayName("BB-08-05 page after the last redirects to page 1")
	void BB_08_05() {
		Resp r = TrungHttp.get("/vets.html?page=3");
		assertThat(r.status()).isEqualTo(302);
		assertThat(r.location()).endsWith("/vets.html?page=1");
	}

	/** PVTĐ không hợp lệ: page=abc không gây lỗi 500 (FR-08-05). */
	@Test
	@DisplayName("BB-08-06 non-numeric page gives no server error")
	void BB_08_06() {
		assertThat(TrungHttp.get("/vets.html?page=abc").status()).isLessThan(500).isGreaterThanOrEqualTo(300);
	}

	/** PVTĐ không hợp lệ: page rỗng (page=) không gây lỗi 500. */
	@Test
	@DisplayName("BB-08-07 empty page value gives no server error")
	void BB_08_07() {
		assertThat(TrungHttp.get("/vets.html?page=").status()).isLessThan(500);
	}

	/** Số quá lớn không vừa kiểu int: không gây lỗi 500. */
	@Test
	@DisplayName("BB-08-08 huge page number gives no server error")
	void BB_08_08() {
		assertThat(TrungHttp.get("/vets.html?page=99999999999").status()).isLessThan(500);
	}

	// ---------- UC08: chuyên khoa ----------

	/** Bác sĩ 0 chuyên khoa (James Carter) hiện "none" (FR-08-02). */
	@Test
	@DisplayName("BB-08-09 vet without specialty shows none")
	void BB_08_09() {
		assertThat(TrungHttp.vetRows(TrungHttp.get("/vets.html").body())).contains("James Carter | none");
	}

	/** Bác sĩ 1 chuyên khoa (Helen Leary) hiện đúng "radiology". */
	@Test
	@DisplayName("BB-08-10 vet with one specialty")
	void BB_08_10() {
		assertThat(TrungHttp.vetRows(TrungHttp.get("/vets.html").body())).contains("Helen Leary | radiology");
	}

	/** Bác sĩ nhiều chuyên khoa (Linda Douglas) hiện cả hai, theo thứ tự chữ cái. */
	@Test
	@DisplayName("BB-08-11 vet with two specialties")
	void BB_08_11() {
		assertThat(TrungHttp.vetRows(TrungHttp.get("/vets.html").body())).contains("Linda Douglas | dentistry surgery");
	}

	// ---------- UC08: điều hướng trang ----------

	/** Trang 1: có liên kết đến trang 2, trang 1 không phải liên kết (FR-08-03). */
	@Test
	@DisplayName("BB-08-12 page links on page 1")
	void BB_08_12() {
		String html = TrungHttp.get("/vets.html?page=1").body();
		assertThat(html).contains("/vets.html?page=2").contains("fa-step-forward").contains("fa-fast-forward");
		assertThat(html).doesNotContain("href=\"/vets.html?page=1\"");
	}

	/** Trang 2 (cuối): có liên kết về trang 1, không có liên kết "next" và "last". */
	@Test
	@DisplayName("BB-08-13 page links on the last page")
	void BB_08_13() {
		String html = TrungHttp.get("/vets.html?page=2").body();
		assertThat(html).contains("href=\"/vets.html?page=1\"");
		assertThat(html).doesNotContain("href=\"/vets.html?page=3\"").doesNotContain("href=\"/vets.html?page=2\"");
	}

	// ---------- UC08: JSON tại /vets ----------

	/** /vets trả 200, JSON, đủ 6 bác sĩ và chuyên khoa đúng (FR-08-06). */
	@Test
	@DisplayName("BB-08-14 /vets returns all vets as JSON")
	void BB_08_14() {
		Resp r = TrungHttp.get("/vets");
		assertThat(r.status()).isEqualTo(200);
		assertThat(r.contentType()).contains("json");
		assertThat(r.body().split("\"firstName\"", -1)).as("number of vets").hasSize(7);
		assertThat(r.body()).contains("\"lastName\":\"Carter\"", "\"lastName\":\"Jenkins\"", "radiology", "surgery",
				"dentistry");
	}

	/** /vets không phân trang: tham số page bị bỏ qua, vẫn trả cả 6 bác sĩ. */
	@Test
	@DisplayName("BB-08-15 /vets ignores the page parameter")
	void BB_08_15() {
		Resp r = TrungHttp.get("/vets?page=2");
		assertThat(r.status()).isEqualTo(200);
		assertThat(r.body().split("\"firstName\"", -1)).hasSize(7);
	}

	/** /vets với Accept: application/xml trả 200 hoặc 406, không phải lỗi 500. */
	@Test
	@DisplayName("BB-08-16 /vets with Accept xml gives no server error")
	void BB_08_16() {
		assertThat(TrungHttp.get("/vets", "application/xml").status()).isIn(200, 406);
	}

	// ---------- Bằng chứng khi lỗi ----------

	/** Nếu test lỗi: hiển thị phản hồi HTTP cuối cùng (kèm mã trạng thái) trong Chrome và chụp ảnh. */
	private void saveEvidenceIfFailed(ExtensionContext context) throws IOException {
		Resp r = TrungHttp.last();
		if (context.getExecutionException().isEmpty() || r == null) {
			return;
		}
		String banner = "<div style=\"background:#fff3cd;border:2px solid #856404;padding:8px;font:14px monospace\">"
				+ r.method() + " " + r.url() + (r.sent().isEmpty() ? "" : " [" + escape(r.sent()) + "]") + " -&gt; HTTP "
				+ r.status() + (r.location().isEmpty() ? "" : ", Location: " + escape(r.location())) + "</div>";
		String body = r.contentType().contains("html") ? "<base href=\"" + TrungHttp.BASE_URL + "/\">" + r.body()
				: "<pre>" + escape(r.body()) + "</pre>";
		String page = "<!DOCTYPE html><html><body>" + banner + "</body></html>" + body;
		String url = "data:text/html;charset=utf-8;base64,"
				+ Base64.getEncoder().encodeToString(page.getBytes(StandardCharsets.UTF_8));
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--headless=new", "--window-size=1280,1000");
		WebDriver driver = new ChromeDriver(options);
		try {
			driver.get(url);
			byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
			Files.createDirectories(TrungBaseTest.SCREENSHOT_DIR);
			Files.write(TrungBaseTest.SCREENSHOT_DIR.resolve(context.getRequiredTestMethod().getName() + ".png"), png);
		}
		finally {
			driver.quit();
		}
	}

	private static String escape(String s) {
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

}
