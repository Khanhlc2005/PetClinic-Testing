package org.springframework.samples.petclinic.selenium.namanh;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Mười bảy ca hộp đen theo bảng thiết kế UC05, không suy ra kỳ vọng từ mã ứng dụng. */
class Uc05PetBlackBoxTests extends PetBlackBoxBase {

	private static final String NEW_PATH = "/owners/1/pets/new";

	private void checkCreated(String caseId, int ownerId, String name, String birthDate, String type,
			List<PetBlackBoxDb.PetRow> before, PetFormPage form) {
		OwnerPetsPage result = form.submitSuccessfully(baseUrl(), ownerId);
		assertThat(result.successMessage()).isNotBlank();
		captureEvidence(caseId + "_success.png");
		PetBlackBoxDb.PetRow row = added(before, ownerId, name, birthDate, type);
		assertThat(result.petNames()).contains(name);
		assertThat(result.petId(name)).isEqualTo(row.id());
		assertThat(result.petRowText(name)).contains(birthDate, type);
	}

	private PetFormPage validForm(int ownerId, String name, String birthDate) {
		return newForm(ownerId).enterName(name).enterBirthDate(birthDate).selectType("cat");
	}

	@Test
	@DisplayName("BB-05-01 Thêm thú hợp lệ với ngày sinh hôm qua")
	void BB_05_01() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = validForm(1, "NamAnhPet_0501", yesterday());
		assertThat(form.ownerName()).isEqualTo("George Franklin");
		checkCreated("BB_05_01", 1, "NamAnhPet_0501", yesterday(), "cat", before, form);
	}

	@Test
	@DisplayName("BB-05-02 Tên rỗng gửi qua HTTP")
	void BB_05_02() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		HttpResponse<String> response = post(NEW_PATH,
			Map.of("name", "", "birthDate", yesterday(), "type", "cat"), "BB_05_02");
		httpFieldError(response, "name", before);
		assertThat(response.body()).contains(yesterday());
	}

	@Test
	@DisplayName("BB-05-03 Tên chỉ có khoảng trắng")
	void BB_05_03() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = validForm(1, "   ", yesterday()).submitWithErrors("name");
		fieldError(form, "name", before, "BB_05_03");
	}

	@Test
	@DisplayName("BB-05-04 Tên đúng 30 ký tự")
	void BB_05_04() {
		String name = "A".repeat(30);
		List<PetBlackBoxDb.PetRow> before = snapshot();
		checkCreated("BB_05_04", 1, name, yesterday(), "cat", before, validForm(1, name, yesterday()));
	}

	@Test
	@DisplayName("BB-05-05 Tên dài 31 ký tự")
	void BB_05_05() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = validForm(1, "A".repeat(31), yesterday()).submitWithErrors("name");
		fieldError(form, "name", before, "BB_05_05");
	}

	@Test
	@DisplayName("BB-05-06 Tên trùng Leo khác hoa thường")
	void BB_05_06() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = validForm(1, "leo", yesterday()).submitWithErrors("name");
		fieldError(form, "name", before, "BB_05_06");
	}

	@Test
	@DisplayName("BB-05-07 Leo và Léo là hai tên khác nhau")
	void BB_05_07() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		checkCreated("BB_05_07", 1, "Léo", yesterday(), "cat", before, validForm(1, "Léo", yesterday()));
	}

	@Test
	@DisplayName("BB-05-08 Khoảng trắng quanh tên trùng Leo")
	void BB_05_08() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = validForm(1, " Leo ", yesterday()).submitWithErrors("name");
		fieldError(form, "name", before, "BB_05_08");
	}

	@Test
	@DisplayName("BB-05-09 Ngày sinh là hôm nay")
	void BB_05_09() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		checkCreated("BB_05_09", 1, "NamAnhPet_0509", today(), "cat", before,
			validForm(1, "NamAnhPet_0509", today()));
	}

	@Test
	@DisplayName("BB-05-10 Ngày sinh là ngày mai")
	void BB_05_10() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		PetFormPage form = validForm(1, "NamAnhPet_0510", tomorrow()).submitWithErrors("birthDate");
		fieldError(form, "birthDate", before, "BB_05_10");
	}

	@Test
	@DisplayName("BB-05-11 Không gửi trường ngày sinh")
	void BB_05_11() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		HttpResponse<String> response = post(NEW_PATH,
			Map.of("name", "NamAnhPet_0511", "type", "cat"), "BB_05_11");
		httpFieldError(response, "birthDate", before);
	}

	@Test
	@DisplayName("BB-05-12 Ngày sinh sai định dạng")
	void BB_05_12() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		HttpResponse<String> response = post(NEW_PATH,
			Map.of("name", "NamAnhPet_0512", "birthDate", today().replace('-', '/'), "type", "cat"),
			"BB_05_12");
		httpFieldError(response, "birthDate", before);
	}

	@Test
	@DisplayName("BB-05-13 Không gửi trường loại thú")
	void BB_05_13() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		HttpResponse<String> response = post(NEW_PATH,
			Map.of("name", "NamAnhPet_0513", "birthDate", yesterday()), "BB_05_13");
		httpFieldError(response, "type", before);
	}

	@Test
	@DisplayName("BB-05-14 Loại thú không thuộc danh sách")
	void BB_05_14() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		HttpResponse<String> response = post(NEW_PATH,
			Map.of("name", "NamAnhPet_0514", "birthDate", yesterday(), "type", "dragon"), "BB_05_14");
		httpFieldError(response, "type", before);
	}

	@Test
	@DisplayName("BB-05-15 Cùng tên Leo ở chủ nuôi khác")
	void BB_05_15() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		checkCreated("BB_05_15", 2, "Leo", yesterday(), "cat", before, validForm(2, "Leo", yesterday()));
		assertThat(db.allPets()).contains(before.stream().filter(p -> p.id() == 1).findFirst().orElseThrow());
	}

	@Test
	@DisplayName("BB-05-16 Chủ nuôi không tồn tại trả 404 cho GET và POST")
	void BB_05_16() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		HttpResponse<String> getResponse = get("/owners/9999/pets/new", "BB_05_16");
		HttpResponse<String> postResponse = post("/owners/9999/pets/new",
			Map.of("name", "NamAnhPet_0516", "birthDate", yesterday(), "type", "cat"), "BB_05_16");
		driver.get(baseUrl() + "/owners/9999/pets/new");
		notFound(getResponse);
		notFound(postResponse);
		unchanged(before);
	}

	@Test
	@DisplayName("BB-05-17 Lưu tên sau khi bỏ khoảng trắng hai đầu")
	void BB_05_17() {
		List<PetBlackBoxDb.PetRow> before = snapshot();
		checkCreated("BB_05_17", 1, "NamAnhTrim", yesterday(), "cat", before,
			validForm(1, "  NamAnhTrim  ", yesterday()));
	}

}
