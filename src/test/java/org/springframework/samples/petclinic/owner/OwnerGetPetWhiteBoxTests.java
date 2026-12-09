package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/**
 * Kiểm thử hộp trắng (đường cơ sở và vòng lặp) cho {@code Owner.getPet(String, boolean)},
 * V(G) = 4. Không cần Spring, chỉ tạo {@link Owner} và {@link Pet}.
 */
class OwnerGetPetWhiteBoxTests {

	/** Tạo một thú có tên và id cho trước (id null nghĩa là thú mới, chưa lưu). */
	private Pet pet(String name, Integer id) {
		Pet pet = new Pet();
		pet.setName(name);
		pet.setId(id);
		return pet;
	}

	/** Tạo một chủ nuôi và thêm các thú vào danh sách thú của họ. */
	private Owner ownerWith(Pet... pets) {
		Owner owner = new Owner();
		for (Pet pet : pets) {
			owner.addPet(pet);
		}
		return owner;
	}

	/** P1: D1 không lặp lần nào, S3. Chủ nuôi không có thú nên trả về null. */
	@Test
	void WB_getPet_P1() {
		assertThat(new Owner().getPet("Leo", false)).isNull();
	}

	/** P2: D1, S1, D2(F), quay lại D1, S3. Một thú tên khác nên trả về null. */
	@Test
	void WB_getPet_P2() {
		assertThat(ownerWith(pet("Max", 1)).getPet("Leo", false)).isNull();
	}

	/**
	 * P3: D2(T), D3(F), quay lại D1, S3. Thú trùng tên nhưng là thú mới và ignoreNew =
	 * true nên bị bỏ qua, trả về null.
	 */
	@Test
	void WB_getPet_P3() {
		assertThat(ownerWith(pet("Leo", null)).getPet("Leo", true)).isNull();
	}

	/**
	 * P4: D2(T), D3(T), S2. Thú trùng tên (khác hoa thường), ignoreNew = false nên trả về
	 * đúng thú đó.
	 */
	@Test
	void WB_getPet_P4() {
		Pet leo = pet("Leo", 1);
		assertThat(ownerWith(leo).getPet("lEO", false)).isSameAs(leo);
	}

	/** L0: vòng lặp chạy 0 lần (không có thú), trả về null. */
	@Test
	void WB_getPet_L0() {
		assertThat(new Owner().getPet("Leo", false)).isNull();
	}

	/** L1: vòng lặp chạy 1 lần, thú không khớp tên, trả về null. */
	@Test
	void WB_getPet_L1() {
		assertThat(ownerWith(pet("Max", 1)).getPet("Leo", false)).isNull();
	}

	/** L2: vòng lặp chạy 2 lần, cả hai thú đều không khớp, trả về null. */
	@Test
	void WB_getPet_L2() {
		assertThat(ownerWith(pet("Max", 1), pet("Rosy", 2)).getPet("Leo", false)).isNull();
	}

	/** Lmatch2: thú khớp ở lần lặp thứ 2, trả về đúng thú đó. */
	@Test
	void WB_getPet_Lmatch2() {
		Pet leo = pet("Leo", 2);
		assertThat(ownerWith(pet("Max", 1), leo).getPet("Leo", false)).isSameAs(leo);
	}

	/**
	 * Thú có tên null: điều kiện compName != null sai nên bỏ qua thú này, trả về null.
	 */
	@Test
	void WB_getPet_NullName() {
		assertThat(ownerWith(pet(null, 1)).getPet("Leo", false)).isNull();
	}

}
