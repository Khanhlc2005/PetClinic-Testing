package org.springframework.samples.petclinic.owner;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.same;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Kiểm thử sáu đường cơ sở và các nhánh bổ sung của PetController.processCreationForm.
 */
@WebMvcTest(value = PetController.class,
		includeFilters = @ComponentScan.Filter(value = PetTypeFormatter.class, type = FilterType.ASSIGNABLE_TYPE))
@DisabledInNativeImage
@DisabledInAotMode
class PetControllerWhiteBoxTests {

	private static final int OWNER_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	@MockitoBean
	private PetTypeRepository types;

	private Owner owner;

	@BeforeEach
	void setUp() {
		PetType cat = new PetType();
		cat.setId(1);
		cat.setName("cat");
		given(types.findPetTypes()).willReturn(List.of(cat));

		owner = new Owner();
		owner.setId(OWNER_ID);
		owner.setFirstName("George");
		owner.setLastName("Franklin");
		Pet leo = new Pet();
		leo.setId(1);
		leo.setName("Leo");
		leo.setType(cat);
		leo.setBirthDate(LocalDate.of(2000, 9, 7));
		owner.addPet(leo);
		given(owners.findById(OWNER_ID)).willReturn(Optional.of(owner));
	}

	private MockHttpServletRequestBuilder validPost(String name, LocalDate birthDate) {
		return post("/owners/{ownerId}/pets/new", OWNER_ID).param("name", name)
			.param("birthDate", birthDate.toString())
			.param("type", "cat");
	}

	/** P1: Không có lỗi; gắn thú, lưu và chuyển về trang chủ nuôi. */
	@Test
	void WB_processCreationForm_P1() throws Exception {
		mockMvc.perform(validPost("Milo", LocalDate.now().minusDays(1)))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/owners/1"))
			.andExpect(flash().attribute("message", "New Pet has been Added"));

		verify(owners).saveAndFlush(same(owner));
		assertEquals(2, owner.getPets().size());
		assertNotNull(owner.getPet("Milo"));
	}

	/** P2: Tên trùng thú đã lưu, không đi tới lời gọi lưu. */
	@Test
	void WB_processCreationForm_P2() throws Exception {
		mockMvc.perform(validPost("leo", LocalDate.now().minusDays(1)))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"))
			.andExpect(model().attributeHasFieldErrorCode("pet", "name", "duplicate"));

		verify(owners, never()).saveAndFlush(any(Owner.class));
		assertEquals(1, owner.getPets().size());
	}

	/** P3: Ngày sinh ở tương lai, không đi tới lời gọi lưu. */
	@Test
	void WB_processCreationForm_P3() throws Exception {
		mockMvc.perform(validPost("Milo", LocalDate.now().plusDays(1)))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"))
			.andExpect(model().attributeHasFieldErrorCode("pet", "birthDate", "typeMismatch.birthDate"));

		verify(owners, never()).saveAndFlush(any(Owner.class));
		assertEquals(1, owner.getPets().size());
	}

	/** P4: Validator đã báo thiếu loại trước khi thân hàm kiểm tra BindingResult. */
	@Test
	void WB_processCreationForm_P4() throws Exception {
		mockMvc
			.perform(post("/owners/{ownerId}/pets/new", OWNER_ID).param("name", "Milo")
				.param("birthDate", LocalDate.now().minusDays(1).toString()))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"))
			.andExpect(model().attributeHasFieldErrorCode("pet", "type", "required"));

		verify(owners, never()).saveAndFlush(any(Owner.class));
		assertEquals(1, owner.getPets().size());
	}

	/** P5: Lỗi ràng buộc tên trùng trong lúc lưu được đưa về form. */
	@Test
	void WB_processCreationForm_P5() throws Exception {
		given(owners.saveAndFlush(any(Owner.class)))
			.willThrow(new DataIntegrityViolationException("Duplicate key: unique_owner_pet_name"));

		mockMvc.perform(validPost("Milo", LocalDate.now().minusDays(1)))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdatePetForm"))
			.andExpect(model().attributeHasFieldErrorCode("pet", "name", "duplicate"));

		verify(owners).saveAndFlush(same(owner));
	}

	/** P6: Lỗi toàn vẹn dữ liệu khác phải được ném lại. */
	@Test
	void WB_processCreationForm_P6() {
		DataIntegrityViolationException expected = new DataIntegrityViolationException("Foreign key violation");
		given(owners.saveAndFlush(any(Owner.class))).willThrow(expected);

		Exception thrown = assertThrows(Exception.class,
				() -> mockMvc.perform(validPost("Milo", LocalDate.now().minusDays(1))));
		Throwable rootCause = thrown;
		while (rootCause.getCause() != null) {
			rootCause = rootCause.getCause();
		}
		assertSame(expected, rootCause);
		verify(owners).saveAndFlush(same(owner));
	}

	/** Tên trống làm điều kiện hasText sai; validator báo lỗi trước khi lưu. */
	@Test
	void WB_processCreationForm_tenTrong() throws Exception {
		mockMvc.perform(validPost("", LocalDate.now().minusDays(1)))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrorCode("pet", "name", "required"));

		verify(owners, never()).saveAndFlush(any(Owner.class));
	}

	/** Ngày sinh null làm điều kiện kiểm tra ngày tương lai dừng sớm. */
	@Test
	void WB_processCreationForm_thieuNgaySinh() throws Exception {
		mockMvc.perform(post("/owners/{ownerId}/pets/new", OWNER_ID).param("name", "Milo").param("type", "cat"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrorCode("pet", "birthDate", "required"));

		verify(owners, never()).saveAndFlush(any(Owner.class));
	}

}
