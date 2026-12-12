package org.springframework.samples.petclinic.selenium.khanhvu;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Direct HTTP helper for UC03/UC04 black-box testing. Used to inspect exact HTTP status
 * codes (e.g., 400/404/500) that WebDriver cannot read directly and to seed isolated test
 * owners via the public HTTP form endpoint.
 *
 * @author Khanh Vu
 */
final class OwnerBlackBoxHttp {

	private static final HttpClient CLIENT = HttpClient.newBuilder()
		.followRedirects(HttpClient.Redirect.NEVER)
		.build();

	private static final Pattern OWNER_ID_PATTERN = Pattern.compile("/owners/(\\d+)");

	private final String baseUrl;

	OwnerBlackBoxHttp(String baseUrl) {
		this.baseUrl = baseUrl.replaceAll("/+$", "");
	}

	HttpResponse<String> get(String path) {
		HttpRequest request = HttpRequest.newBuilder(URI.create(this.baseUrl + path)).GET().build();
		return send(request);
	}

	HttpResponse<String> postForm(String path, Map<String, String> fields) {
		String body = fields.entrySet()
			.stream()
			.map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
			.collect(Collectors.joining("&"));
		HttpRequest request = HttpRequest.newBuilder(URI.create(this.baseUrl + path))
			.header("Content-Type", "application/x-www-form-urlencoded")
			.POST(HttpRequest.BodyPublishers.ofString(body))
			.build();
		return send(request);
	}

	int createOwner(String firstName, String lastName, String address, String city, String telephone) {
		Map<String, String> fields = new LinkedHashMap<>();
		fields.put("firstName", firstName);
		fields.put("lastName", lastName);
		fields.put("address", address);
		fields.put("city", city);
		fields.put("telephone", telephone);
		HttpResponse<String> response = postForm("/owners/new", fields);
		String location = response.headers().firstValue("Location").orElse("");
		Matcher matcher = OWNER_ID_PATTERN.matcher(location);
		if (response.statusCode() != 302 || !matcher.find()) {
			throw new IllegalStateException(
					"Failed to seed owner via POST /owners/new (status=" + response.statusCode() + ", location="
							+ location + ")");
		}
		return Integer.parseInt(matcher.group(1));
	}

	private static HttpResponse<String> send(HttpRequest request) {
		try {
			return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
		}
		catch (IOException ex) {
			throw new IllegalStateException("HTTP request failed: " + request.uri(), ex);
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("HTTP request interrupted: " + request.uri(), ex);
		}
	}

	private static String encode(String value) {
		return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
	}

}
