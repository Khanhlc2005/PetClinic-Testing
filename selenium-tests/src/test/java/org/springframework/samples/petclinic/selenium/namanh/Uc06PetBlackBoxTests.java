package org.springframework.samples.petclinic.selenium.namanh;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Mười ca hộp đen theo bảng thiết kế UC06, dùng thú mẫu Rosy và Jewel. */
class Uc06PetBlackBoxTests extends PetBlackBoxBase {

	private static final String EDIT_PATH = "/owners/3/pets/3/edit";

	private void checkEdited(String caseId, List<PetBlackBoxDb.PetRow> before, PetFormPage form, String name,
			String birthDate, String type) {
		OwnerPetsPage result = form.submitSuccessfully(baseUrl(), 3);
		assertThat(result.successMessage()).isNotBlank();
		captureEvidence(caseId + "_success.png");
		updated(before, 3, name, birthDate, type, 3);
		assertThat(result.petNames()).contains(name, "Jewel").hasSize(2);
		assertThat(result.petId(name)).isEqualTo(3);
		assertThat(result.petRowText(name)).contains(birthDate, type);
	}

	@Test
	@DisplayName("BB-06-01 Sửa Rosy thành Rosa và đổi loại")
	void BB_06_01() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = editForm(3, "Rosy");
		assertThat(form.ownerName()).isEqualTo("Eduardo Rodriquez");
		assertThat(form.fieldValue("name")).isEqualTo("Rosy");
		assertThat(form.fieldValue("birthDate")).isEqualTo("2001-04-17");
		assertThat(form.fieldValue("type")).isEqualTo("dog");
		checkEdited("BB_06_01", before, form.enterName("Rosa").selectType("cat"), "Rosa", "2001-04-17",
			"cat");
		assertThat(OwnerPetsPage.open(driver, wait, baseUrl(), 3).petNames()).doesNotContain("Rosy");
	}

	@Test
	@DisplayName("BB-06-02 Gửi lại dữ liệu Rosy không đổi")
	void BB_06_02() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = editForm(3, "Rosy");
		assertThat(form.fieldValue("name")).isEqualTo("Rosy");
		assertThat(form.fieldValue("birthDate")).isEqualTo("2001-04-17");
		assertThat(form.fieldValue("type")).isEqualTo("dog");
		checkEdited("BB_06_02", before, form, "Rosy", "2001-04-17", "dog");
		unchanged(before);
	}

	@Test
	@DisplayName("BB-06-03 Từ chối đổi Rosy thành jEwEl")
	void BB_06_03() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = editForm(3, "Rosy").enterName("jEwEl").submitWithErrors("name");
		fieldError(form, "name", before, "BB_06_03");
		assertThat(OwnerPetsPage.open(driver, wait, baseUrl(), 3).petNames()).containsExactlyInAnyOrder("Rosy", "Jewel");
	}

	@Test
	@DisplayName("BB-06-04 Từ chối sửa tên thành rỗng")
	void BB_06_04() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = editForm(3, "Rosy").enterName("").submitWithErrors("name");
		fieldError(form, "name", before, "BB_06_04");
	}

	@Test
	@DisplayName("BB-06-05 Không gửi trường ngày sinh khi sửa")
	void BB_06_05() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		HttpResponse<String> response = post(EDIT_PATH, Map.of("name", "Rosy", "type", "dog"), "BB_06_05");
		httpFieldError(response, "birthDate", before);
	}

	@Test
	@DisplayName("BB-06-06 Từ chối sửa ngày sinh thành ngày mai")
	void BB_06_06() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = editForm(3, "Rosy").enterBirthDate(tomorrow()).submitWithErrors("birthDate");
		fieldError(form, "birthDate", before, "BB_06_06");
	}

	@Test
	@DisplayName("BB-06-07 Không gửi trường loại thú khi sửa")
	void BB_06_07() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		HttpResponse<String> response = post(EDIT_PATH,
			Map.of("name", "Rosy", "birthDate", "2001-04-17"), "BB_06_07");
		httpFieldError(response, "type", before);
	}

	@Test
	@DisplayName("BB-06-08 Mã thú không tồn tại trả 404 cho GET và POST")
	void BB_06_08() {
		checkUnknownId("BB_06_08", "/owners/3/pets/9999/edit");
	}

	@Test
	@DisplayName("BB-06-09 Thú thuộc chủ khác trả 404 cho GET và POST")
	void BB_06_09() {
		checkUnknownId("BB_06_09", "/owners/1/pets/3/edit");
	}

	@Test
	@DisplayName("BB-06-10 Chủ nuôi không tồn tại trả 404 cho GET và POST")
	void BB_06_10() {
		checkUnknownId("BB_06_10", "/owners/9999/pets/3/edit");
	}

	private void checkUnknownId(String caseId, String path) {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		HttpResponse<String> getResponse = get(path, caseId);
		HttpResponse<String> postResponse = post(path,
			Map.of("name", "Rosy", "birthDate", "2001-04-17", "type", "dog"), caseId);
		driver.get(baseUrl() + path);
		notFound(getResponse);
		notFound(postResponse);
		unchanged(before);
	}

}
