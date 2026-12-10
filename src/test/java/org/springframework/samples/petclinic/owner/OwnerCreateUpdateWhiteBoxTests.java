package org.springframework.samples.petclinic.owner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * White-box (Basis Path) unit tests for {@link OwnerController#processCreationForm} (V(G)
 * = 2) and {@link OwnerController#processUpdateOwnerForm} (V(G) = 3).
 *
 * @author Khanh Vu
 */
@ExtendWith(MockitoExtension.class)
class OwnerCreateUpdateWhiteBoxTests {

	@Mock
	private OwnerRepository owners;

	@Mock
	private BindingResult result;

	@Mock
	private RedirectAttributes redirectAttributes;

	private OwnerController controller;

	@BeforeEach
	void setUp() {
		this.controller = new OwnerController(this.owners);
	}

	private Owner buildValidOwner(Integer id) {
		Owner owner = new Owner();
		owner.setId(id);
		owner.setFirstName("Khanh");
		owner.setLastName("Vu");
		owner.setAddress("1 Tran Hung Dao St.");
		owner.setCity("Hanoi");
		owner.setTelephone("0912345678");
		return owner;
	}

	// =========================================================================
	// OwnerController.processCreationForm — V(G) = 2 (Paths P1, P2)
	// =========================================================================

	@Test
	@DisplayName("WB-processCreationForm-P1: Path 1 -> 2 -> 4 (BindingResult has validation errors)")
	void testProcessCreationForm_HasErrors_P1() {
		Owner owner = new Owner();
		when(this.result.hasErrors()).thenReturn(true);

		String viewName = this.controller.processCreationForm(owner, this.result, this.redirectAttributes);

		assertThat(viewName).isEqualTo("owners/createOrUpdateOwnerForm");
		verify(this.redirectAttributes).addFlashAttribute("error", "There was an error in creating the owner.");
		verify(this.owners, never()).save(any(Owner.class));
	}

	@Test
	@DisplayName("WB-processCreationForm-P2: Path 1 -> 3 -> 4 (Valid owner saved and redirected)")
	void testProcessCreationForm_ValidOwner_P2() {
		Owner owner = buildValidOwner(11);
		when(this.result.hasErrors()).thenReturn(false);

		String viewName = this.controller.processCreationForm(owner, this.result, this.redirectAttributes);

		assertThat(viewName).isEqualTo("redirect:/owners/11");
		verify(this.owners).save(owner);
		verify(this.redirectAttributes).addFlashAttribute("message", "New Owner Created");
	}

	// =========================================================================
	// OwnerController.processUpdateOwnerForm — V(G) = 3 (Paths P1, P2, P3)
	// =========================================================================

	@Test
	@DisplayName("WB-processUpdateOwnerForm-P1: Path 1 -> 2 -> 6 (BindingResult has validation errors)")
	void testProcessUpdateOwnerForm_HasErrors_P1() {
		Owner owner = buildValidOwner(1);
		when(this.result.hasErrors()).thenReturn(true);

		String viewName = this.controller.processUpdateOwnerForm(owner, this.result, 1, this.redirectAttributes);

		assertThat(viewName).isEqualTo("owners/createOrUpdateOwnerForm");
		verify(this.redirectAttributes).addFlashAttribute("error", "There was an error in updating the owner.");
		verify(this.owners, never()).save(any(Owner.class));
	}

	@Test
	@DisplayName("WB-processUpdateOwnerForm-P2: Path 1 -> 3 -> 4 -> 6 (Owner ID in form mismatches URL ownerId)")
	void testProcessUpdateOwnerForm_IdMismatch_P2() {
		Owner owner = buildValidOwner(2);
		when(this.result.hasErrors()).thenReturn(false);

		String viewName = this.controller.processUpdateOwnerForm(owner, this.result, 1, this.redirectAttributes);

		assertThat(viewName).isEqualTo("redirect:/owners/{ownerId}/edit");
		verify(this.result).rejectValue("id", "mismatch", "The owner ID in the form does not match the URL.");
		verify(this.redirectAttributes).addFlashAttribute("error", "Owner ID mismatch. Please try again.");
		verify(this.owners, never()).save(any(Owner.class));
	}

	@Test
	@DisplayName("WB-processUpdateOwnerForm-P3: Path 1 -> 3 -> 5 -> 6 (Valid owner updated and redirected)")
	void testProcessUpdateOwnerForm_ValidUpdate_P3() {
		Owner owner = buildValidOwner(1);
		when(this.result.hasErrors()).thenReturn(false);

		String viewName = this.controller.processUpdateOwnerForm(owner, this.result, 1, this.redirectAttributes);

		assertThat(viewName).isEqualTo("redirect:/owners/{ownerId}");
		assertThat(owner.getId()).isEqualTo(1);
		verify(this.owners).save(owner);
		verify(this.redirectAttributes).addFlashAttribute("message", "Owner Values Updated");
	}

}
