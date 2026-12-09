package org.springframework.samples.petclinic.selenium.khanhbui;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Hàm hỗ trợ gửi yêu cầu HTTP trực tiếp. Dùng để đọc mã trạng thái (Selenium không đọc
 * được) và để tạo nhanh chủ nuôi làm dữ liệu test.
 */
final class OwnerHttp {

	/** Địa chỉ ứng dụng, đổi bằng -DbaseUrl=... khi chạy test. */
	static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:8080");

	/** Client không tự theo redirect, để đọc được mã 302 và header Location. */
	private static final HttpClient CLIENT = HttpClient.newBuilder()
		.followRedirects(HttpClient.Redirect.NEVER)
		.build();

	private OwnerHttp() {
	}

	/** Tạo tiền tố họ khác nhau cho mỗi lần chạy, để các lần chạy không ảnh hưởng nhau. */
	static String uniquePrefix() {
		return "Bnk" + Long.toString(System.currentTimeMillis(), 36);
	}

	/** Gửi GET đến đường dẫn (ví dụ "/owners/1") và trả về phản hồi. */
	static HttpResponse<String> get(String path) {
		return send(HttpRequest.newBuilder(URI.create(BASE_URL + path)).GET().build());
	}

	/** Tạo một chủ nuôi bằng POST /owners/new và trả về id của chủ nuôi đó. */
	static int createOwner(String firstName, String lastName) {
		String body = "firstName=" + enc(firstName) + "&lastName=" + enc(lastName) + "&address=" + enc("1 Test St.")
				+ "&city=" + enc("Hanoi") + "&telephone=0123456789";
		HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + "/owners/new"))
			.header("Content-Type", "application/x-www-form-urlencoded")
			.POST(HttpRequest.BodyPublishers.ofString(body))
			.build();
		HttpResponse<String> response = send(request);
		// Tạo thành công thì server redirect về /owners/{id}
		String location = response.headers().firstValue("Location").orElse("");
		Matcher m = Pattern.compile("/owners/(\\d+)").matcher(location);
		if (response.statusCode() != 302 || !m.find()) {
			throw new IllegalStateException("Cannot create owner, status " + response.statusCode());
		}
		return Integer.parseInt(m.group(1));
	}

	/** Tạo {@code count} chủ nuôi có họ cùng bắt đầu bằng tiền tố (họ = tiền tố + A, B, C...). */
	static void createOwners(String prefix, int count) {
		for (int i = 0; i < count; i++) {
			createOwner("Test" + i, prefix + (char) ('A' + i));
		}
	}

	/** Gửi yêu cầu và đổi các lỗi kiểm tra (checked) thành lỗi chạy để code test gọn hơn. */
	private static HttpResponse<String> send(HttpRequest request) {
		try {
			return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
		}
		catch (IOException | InterruptedException e) {
			throw new IllegalStateException(e);
		}
	}

	/** Mã hóa giá trị để đưa vào nội dung form. */
	private static String enc(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

}
