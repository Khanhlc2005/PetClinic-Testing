package org.springframework.samples.petclinic.owner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Kiểm thử hộp trắng (đường cơ sở) cho {@code OwnerController.processFindForm}, V(G) = 6.
 * Mỗi test đi qua đúng một đường cơ sở P1..P6 (ký hiệu S, D xem docs/khanhbui).
 */
@WebMvcTest(OwnerController.class)
@DisabledInNativeImage
@DisabledInAotMode
class OwnerControllerWhiteBoxTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	/** Tạo nhanh một chủ nuôi giả với id và họ cho trước. */
	private Owner owner(int id, String lastName) {
		Owner o = new Owner();
		o.setId(id);
		o.setFirstName("First" + id);
		o.setLastName(lastName);
		o.setAddress("1 Main St");
		o.setCity("Madison");
		o.setTelephone("6085551023");
		return o;
	}

	/**
	 * Gói danh sách chủ nuôi thành một trang kết quả (trang đầu, cỡ 5) như repository trả
	 * về.
	 */
	private Page<Owner> page(List<Owner> content) {
		return new PageImpl<>(content, PageRequest.of(0, 5), content.size());
	}

	/**
	 * P1: S1, D1(F), S3, S4, D2(F), D4(F), D5(F), S12. Tìm "Davis", repo trả 2 chủ nuôi,
	 * mong đợi hiện danh sách với totalItems = 2.
	 */
	@Test
	void WB_processFindForm_P1() throws Exception {
		given(owners.findByLastNameStartingWith(eq("Davis"), any(Pageable.class)))
			.willReturn(page(List.of(owner(2, "Davis"), owner(4, "Davis"))));

		mockMvc.perform(get("/owners").param("lastName", "Davis"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/ownersList"))
			.andExpect(model().attribute("totalItems", 2L));
	}

	/**
	 * P2: D1(T), S2, S4, D2(F), D4(F), D5(F), S12. Không gửi họ nên tìm bằng chuỗi rỗng,
	 * repo trả 3 chủ nuôi, mong đợi hiện danh sách.
	 */
	@Test
	void WB_processFindForm_P2() throws Exception {
		given(owners.findByLastNameStartingWith(eq(""), any(Pageable.class)))
			.willReturn(page(List.of(owner(1, "A"), owner(2, "B"), owner(3, "C"))));

		mockMvc.perform(get("/owners"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/ownersList"))
			.andExpect(model().attribute("totalItems", 3L));
	}

	/**
	 * P3: D2(T), S5, D3(T), S6, S7. Trang 99 vượt quá, có họ nên mong đợi chuyển về trang
	 * 1 và giữ lại họ.
	 */
	@Test
	void WB_processFindForm_P3() throws Exception {
		given(owners.findByLastNameStartingWith(eq("Davis"), any(Pageable.class)))
			.willReturn(page(List.of(owner(2, "Davis"), owner(4, "Davis"))));

		mockMvc.perform(get("/owners").param("lastName", "Davis").param("page", "99"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners?page=1&lastName=Davis"));
	}

	/**
	 * P4: D2(T), S5, D3(F), S7. Trang 0 không hợp lệ, không có họ nên mong đợi chuyển về
	 * trang 1, không kèm họ.
	 */
	@Test
	void WB_processFindForm_P4() throws Exception {
		given(owners.findByLastNameStartingWith(eq(""), any(Pageable.class)))
			.willReturn(page(List.of(owner(1, "A"), owner(2, "B"))));

		mockMvc.perform(get("/owners").param("page", "0"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners?page=1"));
	}

	/**
	 * P5: D2(F), D4(T), S8, S9. Repo trả trang rỗng, mong đợi ở lại trang tìm và có lỗi ở
	 * trường lastName.
	 */
	@Test
	void WB_processFindForm_P5() throws Exception {
		given(owners.findByLastNameStartingWith(eq("Zzzz"), any(Pageable.class))).willReturn(page(List.of()));

		mockMvc.perform(get("/owners").param("lastName", "Zzzz"))
			.andExpect(status().isOk())
			.andExpect(view().name("owners/findOwners"))
			.andExpect(model().attributeHasFieldErrors("owner", "lastName"));
	}

	/**
	 * P6: D2(F), D4(F), D5(T), S10, S11. Repo trả đúng 1 chủ nuôi, mong đợi chuyển thẳng
	 * đến trang chi tiết của chủ nuôi đó.
	 */
	@Test
	void WB_processFindForm_P6() throws Exception {
		given(owners.findByLastNameStartingWith(eq("Franklin"), any(Pageable.class)))
			.willReturn(page(List.of(owner(1, "Franklin"))));

		mockMvc.perform(get("/owners").param("lastName", "Franklin"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/1"));
	}

}
