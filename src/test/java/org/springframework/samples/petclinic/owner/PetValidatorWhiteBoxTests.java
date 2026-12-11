package org.springframework.samples.petclinic.owner;

import java.time.LocalDate;
import java.util.HashMap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.validation.Errors;
import org.springframework.validation.MapBindingResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Kiểm thử năm đường cơ sở và nhánh bổ sung của PetValidator.validate. */
@DisabledInNativeImage
class PetValidatorWhiteBoxTests {

	private final PetValidator validator = new PetValidator();

	private Pet pet;

	private Errors errors;

	@BeforeEach
	void setUp() {
		PetType cat = new PetType();
		cat.setName("cat");
		pet = new Pet();
		pet.setName("Buddy");
		pet.setType(cat);
		pet.setBirthDate(LocalDate.now().minusDays(1));
		errors = new MapBindingResult(new HashMap<>(), "pet");
	}

	private void assertOnlyError(String field, String code) {
		assertEquals(1, errors.getErrorCount());
		assertNotNull(errors.getFieldError(field));
		assertEquals(code, errors.getFieldError(field).getCode());
	}

	/** P1: Mọi trường hợp lệ. */
	@Test
	void WB_validate_P1() {
		validator.validate(pet, errors);

		assertFalse(errors.hasErrors());
	}

	/** P2: Tên chỉ có khoảng trắng; nhánh else-if độ dài bị bỏ qua. */
	@Test
	void WB_validate_P2() {
		pet.setName("   ");

		validator.validate(pet, errors);

		assertOnlyError("name", "required");
	}

	/** P3: Tên dài hơn giới hạn 30 ký tự. */
	@Test
	void WB_validate_P3() {
		pet.setName("A".repeat(31));

		validator.validate(pet, errors);

		assertOnlyError("name", "size");
	}

	/** P4: Thú mới thiếu loại. */
	@Test
	void WB_validate_P4() {
		pet.setType(null);

		validator.validate(pet, errors);

		assertOnlyError("type", "required");
	}

	/** P5: Ngày sinh trống. */
	@Test
	void WB_validate_P5() {
		pet.setBirthDate(null);

		validator.validate(pet, errors);

		assertOnlyError("birthDate", "required");
	}

	/** Thú đã có ID và thiếu loại: ghi nhận hành vi hiện tại của validator. */
	@Test
	void WB_validate_thuDaLuuThieuLoai() {
		pet.setId(2);
		pet.setType(null);

		validator.validate(pet, errors);

		assertFalse(errors.hasErrors());
	}

}
