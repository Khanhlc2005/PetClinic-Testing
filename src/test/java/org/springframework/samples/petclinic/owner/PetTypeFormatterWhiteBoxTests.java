package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.text.ParseException;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

/**
 * Kiểm thử hộp trắng và kiểm thử vòng lặp cho {@code PetTypeFormatter.parse}, V(G) = 3
 * (D1: vòng {@code for}, D2: {@code Objects.equals(type.getName(), text)}). Không cần
 * Spring: repository loại thú là đối tượng giả.
 */
class PetTypeFormatterWhiteBoxTests {

	private final PetTypeRepository types = mock(PetTypeRepository.class);

	private final PetTypeFormatter formatter = new PetTypeFormatter(types);

	private PetType type(int id, String name) {
		PetType type = new PetType();
		type.setId(id);
		type.setName(name);
		return type;
	}

	/** P1 (L0): D1 không lặp lần nào. Không có loại thú nào: ném ParseException. */
	@Test
	void WB_parse_P1() {
		given(types.findPetTypes()).willReturn(List.of());

		assertThatThrownBy(() -> formatter.parse("cat", Locale.ENGLISH)).isInstanceOf(ParseException.class)
			.hasMessage("type not found: cat");
	}

	/** P2: D1(T), D2(T), S3. Loại đầu tiên khớp: trả về đúng loại đó. */
	@Test
	void WB_parse_P2() throws ParseException {
		PetType cat = type(1, "cat");
		given(types.findPetTypes()).willReturn(List.of(cat, type(2, "dog")));

		assertThat(formatter.parse("cat", Locale.ENGLISH)).isSameAs(cat);
	}

	/**
	 * P3: D1(T), D2(F), D1(F). Một loại không khớp rồi hết danh sách: ném ParseException.
	 */
	@Test
	void WB_parse_P3() {
		given(types.findPetTypes()).willReturn(List.of(type(1, "cat")));

		assertThatThrownBy(() -> formatter.parse("dog", Locale.ENGLISH)).isInstanceOf(ParseException.class)
			.hasMessage("type not found: dog");
	}

	// ---------- Kiểm thử vòng lặp ----------

	/** L0: vòng lặp 0 lần (cùng dữ liệu với P1, giữ riêng để đối chiếu). */
	@Test
	void WB_parse_L0() {
		given(types.findPetTypes()).willReturn(List.of());

		assertThatThrownBy(() -> formatter.parse("lizard", Locale.ENGLISH)).isInstanceOf(ParseException.class);
	}

	/** L1: vòng lặp đúng 1 lần và khớp ngay, trả về loại đó. */
	@Test
	void WB_parse_L1() throws ParseException {
		PetType cat = type(1, "cat");
		given(types.findPetTypes()).willReturn(List.of(cat));

		assertThat(formatter.parse("cat", Locale.ENGLISH)).isSameAs(cat);
	}

	/** L2: vòng lặp 2 lần, cả hai đều không khớp: ném ParseException. */
	@Test
	void WB_parse_L2() {
		given(types.findPetTypes()).willReturn(List.of(type(1, "cat"), type(2, "dog")));

		assertThatThrownBy(() -> formatter.parse("bird", Locale.ENGLISH)).isInstanceOf(ParseException.class);
	}

	/** Lmatch2: khớp ở lần lặp thứ 2, trả về loại thứ hai (không dừng ở loại đầu). */
	@Test
	void WB_parse_Lmatch2() throws ParseException {
		PetType dog = type(2, "dog");
		given(types.findPetTypes()).willReturn(List.of(type(1, "cat"), dog));

		assertThat(formatter.parse("dog", Locale.ENGLISH)).isSameAs(dog);
	}

	/** Lmatch_last: khớp ở lần lặp cuối của 6 loại (dữ liệu mẫu), trả về "snake". */
	@Test
	void WB_parse_LmatchLast() throws ParseException {
		PetType snake = type(6, "snake");
		given(types.findPetTypes()).willReturn(
				List.of(type(1, "bird"), type(2, "cat"), type(3, "dog"), type(4, "hamster"), type(5, "lizard"), snake));

		assertThat(formatter.parse("snake", Locale.ENGLISH)).isSameAs(snake);
	}

	/**
	 * Điều kiện D2 với text null: không khớp loại có tên, ném ParseException, không NPE.
	 */
	@Test
	void WB_parse_NullText() {
		given(types.findPetTypes()).willReturn(List.of(type(1, "cat")));

		assertThatThrownBy(() -> formatter.parse(null, Locale.ENGLISH)).isInstanceOf(ParseException.class);
	}

	/**
	 * Điều kiện D2 với tên loại null: không khớp "cat", ném ParseException, không NPE.
	 */
	@Test
	void WB_parse_NullTypeName() {
		given(types.findPetTypes()).willReturn(List.of(type(1, null)));

		assertThatThrownBy(() -> formatter.parse("cat", Locale.ENGLISH)).isInstanceOf(ParseException.class);
	}

}
