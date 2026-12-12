package org.springframework.samples.petclinic.selenium.trung;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Hàm hỗ trợ gửi yêu cầu HTTP trực tiếp, không đi qua trình duyệt. Dùng để kiểm tra phía
 * server (mã trạng thái, header Location, nội dung) và để tạo nhanh dữ liệu test. Client
 * không theo redirect nên đọc được mã 302 và Location. Mọi yêu cầu gửi header
 * Accept-Language: en để thông báo lỗi luôn bằng tiếng Anh.
 */
final class TrungHttp {

	/** Địa chỉ ứng dụng, đổi bằng -DbaseUrl=... khi chạy test. */
	static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");

	private static final HttpClient CLIENT = HttpClient.newBuilder()
		.followRedirects(HttpClient.Redirect.NEVER)
		.build();

	/** Kết quả một yêu cầu: mã trạng thái, header Location (rỗng nếu không có), nội dung. */
	record Resp(String method, String url, String sent, int status, String contentType, String location,
			String body) {
	}

	/** Yêu cầu gần nhất của luồng hiện tại, dùng để chụp bằng chứng khi test lỗi. */
	private static volatile Resp last;

	private TrungHttp() {
	}

	static Resp last() {
		return last;
	}

	/** Tiền tố tên duy nhất cho mỗi lần chạy, để các lần chạy không đụng nhau. */
	static String uniquePrefix() {
		return "Trg" + Long.toString(System.currentTimeMillis(), 36);
	}

	static Resp get(String path) {
		return get(path, null);
	}

	/** GET với header Accept tùy chọn (null nếu không đặt). */
	static Resp get(String path, String accept) {
		HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(BASE_URL + path))
			.header("Accept-Language", "en")
			.GET();
		if (accept != null) {
			builder.header("Accept", accept);
		}
		return send(builder.build(), "GET", path, "");
	}

	/** POST dữ liệu dạng form (application/x-www-form-urlencoded). */
	static Resp post(String path, Map<String, String> fields) {
		StringBuilder body = new StringBuilder();
		fields.forEach((k, v) -> {
			if (body.length() > 0) {
				body.append('&');
			}
			body.append(enc(k)).append('=').append(enc(v));
		});
		HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
			.header("Content-Type", "application/x-www-form-urlencoded")
			.header("Accept-Language", "en")
			.POST(HttpRequest.BodyPublishers.ofString(body.toString()))
			.build();
		return send(request, "POST", path, body.toString());
	}

	/** POST form thêm lịch khám với ngày và mô tả cho trước. */
	static Resp postVisit(int ownerId, int petId, String date, String description) {
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put("date", date);
		fields.put("description", description);
		return post("/owners/" + ownerId + "/pets/" + petId + "/visits/new", fields);
	}

	/** Tạo một chủ nuôi, trả về id (lấy từ header Location của redirect). */
	static int createOwner(String firstName, String lastName) {
		Map<String, String> f = new LinkedHashMap<>();
		f.put("firstName", firstName);
		f.put("lastName", lastName);
		f.put("address", "1 Test St.");
		f.put("city", "Hanoi");
		f.put("telephone", "0123456789");
		Resp r = post("/owners/new", f);
		Matcher m = Pattern.compile("/owners/(\\d+)").matcher(r.location());
		if (r.status() != 302 || !m.find()) {
			throw new IllegalStateException("Cannot create owner, status " + r.status());
		}
		return Integer.parseInt(m.group(1));
	}

	/** Tạo một thú cho chủ nuôi, trả về id của thú (đọc từ trang chi tiết chủ nuôi). */
	static int createPet(int ownerId, String name, String type) {
		Map<String, String> f = new LinkedHashMap<>();
		f.put("name", name);
		f.put("birthDate", "2020-01-01");
		f.put("type", type);
		Resp r = post("/owners/" + ownerId + "/pets/new", f);
		if (r.status() != 302) {
			throw new IllegalStateException("Cannot create pet, status " + r.status());
		}
		Matcher m = Pattern.compile("pets/(\\d+)/edit").matcher(get("/owners/" + ownerId).body());
		int id = -1;
		while (m.find()) {
			id = Integer.parseInt(m.group(1));
		}
		if (id < 0) {
			throw new IllegalStateException("Pet not found on owner page");
		}
		return id;
	}

	/** Thông báo lỗi của một trường trong form (null nếu trường đó không có lỗi). */
	static String fieldError(String html, String field) {
		Matcher m = Pattern
			.compile("form-group has-error\">\\s*<label for=\"" + field + "\"[\\s\\S]*?help-inline\">([^<]*)</span>")
			.matcher(html);
		return m.find() ? m.group(1) : null;
	}

	/** Các dòng của bảng bác sĩ trong trang /vets.html, mỗi dòng dạng "Tên | chuyên khoa". */
	static List<String> vetRows(String html) {
		List<String> rows = new ArrayList<>();
		Matcher body = Pattern.compile("<tbody>([\\s\\S]*?)</tbody>").matcher(html);
		if (!body.find()) {
			return rows;
		}
		Matcher tr = Pattern.compile("<tr>\\s*<td>([\\s\\S]*?)</td>\\s*<td>([\\s\\S]*?)</td>\\s*</tr>")
			.matcher(body.group(1));
		while (tr.find()) {
			rows.add(text(tr.group(1)) + " | " + text(tr.group(2)));
		}
		return rows;
	}

	/** Bỏ thẻ HTML và gộp khoảng trắng. */
	private static String text(String html) {
		return html.replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
	}

	private static Resp send(HttpRequest request, String method, String path, String sent) {
		try {
			HttpResponse<String> r = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
			Resp resp = new Resp(method, path, sent, r.statusCode(), r.headers().firstValue("Content-Type").orElse(""),
					r.headers().firstValue("Location").orElse(""), r.body());
			last = resp;
			return resp;
		}
		catch (IOException | InterruptedException e) {
			throw new IllegalStateException(e);
		}
	}

	private static String enc(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

}
