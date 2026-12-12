package org.springframework.samples.petclinic.selenium.namanh;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;

import static org.assertj.core.api.Assertions.assertThat;

/** Điều kiện đầu, thao tác chung và cách đối chiếu dữ liệu cho 27 ca hộp đen. */
abstract class PetBlackBoxBase extends PetBaseTest {

	protected final PetBlackBoxDb db = new PetBlackBoxDb();

	private PetBlackBoxHttp http;

	@BeforeEach
	void requireSampleData() {
		http = new PetBlackBoxHttp(baseUrl());
		List<PetBlackBoxDb.PetRow> pets = db.allPets();
		assertThat(pets).as("Mỗi ca BB phải bắt đầu từ dữ liệu MySQL mẫu sạch").hasSize(13);
		assertThat(pets).anySatisfy(p -> assertThat(p).satisfies(row -> {
			assertThat(row.id()).isEqualTo(1);
			assertThat(row.name()).isEqualTo("Leo");
			assertThat(row.ownerId()).isEqualTo(1);
		}));
		assertThat(pets).contains(new PetBlackBoxDb.PetRow(3, "Rosy", LocalDate.of(2001, 4, 17), "dog", 3),
			new PetBlackBoxDb.PetRow(4, "Jewel", LocalDate.of(2000, 3, 7), "dog", 3));
	}

	@AfterEach
	void recordDatabaseAfterCase(TestInfo info) {
		StringBuilder data = new StringBuilder("id\tten\tngay_sinh\tloai\tchu_nuoi\n");
		for (PetBlackBoxDb.PetRow row : db.allPets()) {
			data.append(row.id()).append('\t').append(row.name()).append('\t').append(row.birthDate())
				.append('\t').append(row.type()).append('\t').append(row.ownerId()).append('\n');
		}
		Path path = Path.of("../docs/namanh/blackbox-evidence", info.getTestMethod().orElseThrow().getName()
				+ "_db.tsv").toAbsolutePath().normalize();
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, data);
		}
		catch (IOException ex) {
			throw new IllegalStateException("Không lưu được dữ liệu MySQL sau ca kiểm thử", ex);
		}
	}

	protected final String yesterday() {
		return LocalDate.now().minusDays(1).toString();
	}

	protected final String today() {
		return LocalDate.now().toString();
	}

	protected final String tomorrow() {
		return LocalDate.now().plusDays(1).toString();
	}

	protected final PetFormPage newForm(int ownerId) {
		return OwnerPetsPage.open(driver, wait, baseUrl(), ownerId).addPet();
	}

	protected final PetFormPage editForm(int ownerId, String name) {
		return OwnerPetsPage.open(driver, wait, baseUrl(), ownerId).editPet(name);
	}

	protected final List<PetBlackBoxDb.PetRow> snapshot() {
		return db.allPets();
	}

	protected final void unchanged(List<PetBlackBoxDb.PetRow> before) {
		assertThat(db.allPets()).as("Dữ liệu thú không được thay đổi").containsExactlyElementsOf(before);
	}

	protected final PetBlackBoxDb.PetRow added(List<PetBlackBoxDb.PetRow> before, int ownerId, String name,
			String birthDate, String type) {
		List<PetBlackBoxDb.PetRow> after = db.allPets();
		assertThat(after).hasSize(before.size() + 1).containsAll(before);
		PetBlackBoxDb.PetRow created = after.stream()
			.filter(row -> before.stream().noneMatch(old -> old.id() == row.id()))
			.findFirst()
			.orElseThrow(() -> new AssertionError("Không tìm thấy thú mới trong MySQL"));
		assertThat(created.ownerId()).isEqualTo(ownerId);
		assertThat(created.name()).isEqualTo(name);
		assertThat(created.birthDate()).isEqualTo(LocalDate.parse(birthDate));
		assertThat(created.type()).isEqualTo(type);
		return created;
	}

	protected final void updated(List<PetBlackBoxDb.PetRow> before, int petId, String name, String birthDate,
			String type, int ownerId) {
		List<PetBlackBoxDb.PetRow> after = db.allPets();
		assertThat(after).hasSize(before.size());
		for (PetBlackBoxDb.PetRow old : before) {
			if (old.id() != petId) {
				assertThat(after).contains(old);
			}
		}
		assertThat(after).contains(new PetBlackBoxDb.PetRow(petId, name, LocalDate.parse(birthDate), type, ownerId));
	}

	protected final void fieldError(PetFormPage form, String field, List<PetBlackBoxDb.PetRow> before,
				String caseId) {
		assertThat(form.fieldError(field)).as("Lỗi phải hiển thị tại trường " + field).isNotBlank();
		captureEvidence(caseId + "_error.png");
		unchanged(before);
	}

	protected final HttpResponse<String> get(String path, String caseId) {
		HttpResponse<String> response = http.get(path);
		saveResponse(caseId + "_GET", response);
		return response;
	}

	protected final HttpResponse<String> post(String path, Map<String, String> fields, String caseId) {
		HttpResponse<String> response = http.post(path, fields);
		saveResponse(caseId + "_POST", response);
		return response;
	}

	protected final void httpFieldError(HttpResponse<String> response, String field,
				List<PetBlackBoxDb.PetRow> before) {
		assertThat(response.statusCode()).as("Dữ liệu sai phải trở lại form, không trả lỗi máy chủ").isEqualTo(200);
		String html = response.body();
		String pattern = "(?s)<div[^>]*class=\"[^\"]*has-error[^\"]*\"[^>]*>\\s*<label[^>]*for=\""
				+ Pattern.quote(field) + "\"";
		assertThat(Pattern.compile(pattern).matcher(html).find())
			.as("Form phải báo lỗi đúng trường " + field).isTrue();
		unchanged(before);
	}

	protected final void notFound(HttpResponse<String> response) {
		assertThat(response.statusCode()).as("ID không hợp lệ phải trả HTTP 404").isEqualTo(404);
		assertThat(response.body()).as("Trang 404 cần có nội dung rõ ràng").contains("404");
	}

	private void saveResponse(String name, HttpResponse<String> response) {
		Path dir = Path.of("../docs/namanh/blackbox-evidence").toAbsolutePath().normalize();
		String content = "Mã HTTP: " + response.statusCode() + "\nĐịa chỉ: " + response.uri() + "\nLocation: "
				+ response.headers().firstValue("Location").orElse("") + "\n\n" + response.body();
		try {
			Files.createDirectories(dir);
			Files.writeString(dir.resolve(name + ".txt"), content);
		}
		catch (IOException ex) {
			throw new IllegalStateException("Không lưu được phản hồi HTTP của " + name, ex);
		}
	}

}
