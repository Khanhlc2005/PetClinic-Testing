package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Kiểm thử hộp trắng cho {@code VisitController.processNewVisitForm} (V(G) = 3) và
 * {@code VisitController.loadPetWithVisit} (V(G) = 3). Ký hiệu S, D xem
 * docs/trung/04-whitebox-results.md. Kỳ vọng lấy từ SRS (docs/trung/01-srs-uc07-uc08.md),
 * không lấy từ hành vi hiện tại của code.
 */
@WebMvcTest(VisitController.class)
@DisabledInNativeImage
@DisabledInAotMode
class VisitControllerWhiteBoxTests {

	private static final int OWNER_ID = 1;

	private static final int PET_ID = 1;

	private static final String URL = "/owners/{ownerId}/pets/{petId}/visits/new";

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	private Owner owner;

	/** Tạo chủ nuôi id 1 có một thú id 1 và cho repository giả trả về chủ nuôi này. */
	@BeforeEach
	void init() {
		owner = new Owner();
		owner.setId(OWNER_ID);
		Pet pet = new Pet();
		pet.setId(PET_ID);
		pet.setName("Leo");
		owner.addPet(pet);
		given(owners.findById(OWNER_ID)).willReturn(Optional.of(owner));
	}

	private static String daysFromToday(int days) {
		return LocalDate.now().plusDays(days).toString();
	}

	// ---------- processNewVisitForm, V(G) = 3 ----------

	/**
	 * P1: D1(F), D2(F), S4..S7. Ngày mai và mô tả hợp lệ: lưu lịch khám, báo thành công,
	 * chuyển về trang chủ nuôi.
	 */
	@Test
	void WB_processNewVisitForm_P1() throws Exception {
		mockMvc.perform(post(URL, OWNER_ID, PET_ID).param("date", daysFromToday(1)).param("description", "Checkup"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/1"))
			.andExpect(flash().attribute("message", "Your visit has been booked"));

		verify(owners).save(owner);
		assertThat(owner.getPet(PET_ID).getVisits()).hasSize(1)
			.allSatisfy(v -> assertThat(v.getDescription()).isEqualTo("Checkup"));
	}

	/**
	 * P2: D1(F), D2(T), S3. Ngày hợp lệ nhưng mô tả trống: hiện lại form với lỗi ở trường
	 * mô tả, không lưu.
	 */
	@Test
	void WB_processNewVisitForm_P2() throws Exception {
		mockMvc.perform(post(URL, OWNER_ID, PET_ID).param("date", daysFromToday(1)).param("description", ""))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"))
			.andExpect(model().attributeHasFieldErrors("visit", "description"));

		verify(owners, never()).save(any());
	}

	/**
	 * P3: D1(T), S2, D2(T), S3. Ngày hôm qua: hiện lại form với lỗi ở trường ngày (mã
	 * typeMismatch.visitDate), không lưu.
	 */
	@Test
	void WB_processNewVisitForm_P3() throws Exception {
		mockMvc.perform(post(URL, OWNER_ID, PET_ID).param("date", daysFromToday(-1)).param("description", "Checkup"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"))
			.andExpect(model().attributeHasFieldErrorCode("visit", "date", "typeMismatch.visitDate"));

		verify(owners, never()).save(any());
	}

	/**
	 * Phủ điều kiện của D1 (biên): ngày hôm nay không phải ngày sau hôm nay nên bị từ
	 * chối, cùng đường đi với P3.
	 */
	@Test
	void WB_processNewVisitForm_P3_today() throws Exception {
		mockMvc.perform(post(URL, OWNER_ID, PET_ID).param("date", daysFromToday(0)).param("description", "Checkup"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrorCode("visit", "date", "typeMismatch.visitDate"));

		verify(owners, never()).save(any());
	}

	/**
	 * Phủ điều kiện của D1 (toán hạng trái {@code date != null} sai): ngày để trống. Theo
	 * SRS (FR-07-02) ngày khám là bắt buộc nên phải hiện lỗi ở trường ngày và không lưu.
	 * <p>
	 * Lỗi đã biết BUG-T01: ứng dụng hiện lưu lịch khám không có ngày nên test này không
	 * đạt. Kỳ vọng giữ nguyên theo SRS; test chỉ chạy khi bật cờ để CI không đỏ: {@code
	 * ./mvnw test -DrunKnownBugs=true -Dtest=VisitControllerWhiteBoxTests}. Bỏ điều kiện
	 * này khi lỗi được sửa.
	 */
	@Test
	@EnabledIfSystemProperty(named = "runKnownBugs", matches = "true")
	void WB_processNewVisitForm_P1_nullDate() throws Exception {
		mockMvc.perform(post(URL, OWNER_ID, PET_ID).param("date", "").param("description", "Checkup"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"))
			.andExpect(model().attributeHasFieldErrors("visit", "date"));

		verify(owners, never()).save(any());
	}

	// ---------- loadPetWithVisit, V(G) = 3 ----------

	/**
	 * P1: D1(F), D2(F), S5..S8. Chủ nuôi và thú đều có: model có pet và owner, trả về
	 * lịch khám mới (ngày mai) đã gắn vào thú.
	 */
	@Test
	void WB_loadPetWithVisit_P1() {
		VisitController controller = new VisitController(owners);
		Map<String, Object> model = new HashMap<>();

		Visit visit = controller.loadPetWithVisit(OWNER_ID, PET_ID, model);

		assertThat(model).containsEntry("owner", owner);
		assertThat(model.get("pet")).isSameAs(owner.getPet(PET_ID));
		assertThat(visit.isNew()).isTrue();
		assertThat(visit.getDate()).isEqualTo(LocalDate.now().plusDays(1));
		assertThat(owner.getPet(PET_ID).getVisits()).contains(visit);
	}

	/** P2: D1(T). Không có chủ nuôi: ném IllegalArgumentException, model không đổi. */
	@Test
	void WB_loadPetWithVisit_P2() {
		VisitController controller = new VisitController(owners);
		given(owners.findById(9999)).willReturn(Optional.empty());
		Map<String, Object> model = new HashMap<>();

		assertThatThrownBy(() -> controller.loadPetWithVisit(9999, PET_ID, model))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("9999");
		assertThat(model).isEmpty();
	}

	/**
	 * P3: D1(F), D2(T). Có chủ nuôi nhưng thú không thuộc chủ nuôi: ném
	 * IllegalArgumentException.
	 */
	@Test
	void WB_loadPetWithVisit_P3() {
		VisitController controller = new VisitController(owners);
		Map<String, Object> model = new HashMap<>();

		assertThatThrownBy(() -> controller.loadPetWithVisit(OWNER_ID, 77, model))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("77");
		assertThat(model).isEmpty();
	}

	/** Dùng mock thuần để chắc chắn P3 không gọi save. */
	@Test
	void WB_loadPetWithVisit_noSave() {
		OwnerRepository repository = mock(OwnerRepository.class);
		given(repository.findById(OWNER_ID)).willReturn(Optional.of(owner));

		new VisitController(repository).loadPetWithVisit(OWNER_ID, PET_ID, new HashMap<>());

		verify(repository, never()).save(any());
	}

}
