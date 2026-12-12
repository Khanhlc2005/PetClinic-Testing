package org.springframework.samples.petclinic.vet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

/**
 * Kiểm thử hộp trắng cho {@code VetController.showVetList}, V(G) = 2 (một điểm quyết định
 * D1: {@code page < 1 || page > Math.max(totalPages, 1)}). Gọi thẳng phương thức với
 * repository giả; cỡ trang là 5 như trong controller.
 */
class VetControllerWhiteBoxTests {

	private final VetRepository vets = mock(VetRepository.class);

	private final VetController controller = new VetController(vets);

	private final Model model = new ExtendedModelMap();

	private final RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

	/** Cho repository giả trả về n bác sĩ, cắt theo trang đã yêu cầu như JPA thật. */
	private void givenVets(int n) {
		List<Vet> all = new ArrayList<>();
		for (int i = 1; i <= n; i++) {
			Vet vet = new Vet();
			vet.setId(i);
			vet.setFirstName("First" + i);
			vet.setLastName("Last" + i);
			all.add(vet);
		}
		given(vets.findAll(any(Pageable.class))).willAnswer(invocation -> {
			Pageable pageable = invocation.getArgument(0);
			int from = (int) Math.min(pageable.getOffset(), all.size());
			int to = Math.min(from + pageable.getPageSize(), all.size());
			Page<Vet> page = new PageImpl<>(all.subList(from, to), pageable, all.size());
			return page;
		});
	}

	/** P1: D1(F). Trang 1 của 6 bác sĩ: hiện view danh sách với 5 bác sĩ, 2 trang. */
	@Test
	void WB_showVetList_P1() {
		givenVets(6);

		String view = controller.showVetList(1, model, redirect);

		assertThat(view).isEqualTo("vets/vetList");
		assertThat(model.getAttribute("currentPage")).isEqualTo(1);
		assertThat(model.getAttribute("totalPages")).isEqualTo(2);
		assertThat(model.getAttribute("totalItems")).isEqualTo(6L);
		assertThat((List<?>) model.getAttribute("listVets")).hasSize(5);
		assertThat(redirect.getAttribute("page")).isNull();
	}

	/** P2: D1(T). Trang 99 vượt trang cuối: chuyển về /vets.html?page=1. */
	@Test
	void WB_showVetList_P2() {
		givenVets(6);

		String view = controller.showVetList(99, model, redirect);

		assertThat(view).isEqualTo("redirect:/vets.html");
		assertThat(redirect.getAttribute("page")).isEqualTo("1");
		assertThat(model.getAttribute("listVets")).isNull();
	}

	/** Biên dưới: page = 0 (page &lt; 1 đúng) chuyển về trang 1. */
	@Test
	void WB_showVetList_B0() {
		givenVets(6);

		assertThat(controller.showVetList(0, model, redirect)).isEqualTo("redirect:/vets.html");
		assertThat(redirect.getAttribute("page")).isEqualTo("1");
	}

	/** Biên dưới: page = -1 chuyển về trang 1. */
	@Test
	void WB_showVetList_BNegative() {
		givenVets(6);

		assertThat(controller.showVetList(-1, model, redirect)).isEqualTo("redirect:/vets.html");
		assertThat(redirect.getAttribute("page")).isEqualTo("1");
	}

	/** Biên trên: trang cuối (2) của 6 bác sĩ hợp lệ, có đúng 1 bác sĩ. */
	@Test
	void WB_showVetList_BLast() {
		givenVets(6);

		assertThat(controller.showVetList(2, model, redirect)).isEqualTo("vets/vetList");
		assertThat((List<?>) model.getAttribute("listVets")).hasSize(1);
	}

	/** Biên trên: trang cuối + 1 (3) không hợp lệ, chuyển về trang 1. */
	@Test
	void WB_showVetList_BLastPlus1() {
		givenVets(6);

		assertThat(controller.showVetList(3, model, redirect)).isEqualTo("redirect:/vets.html");
		assertThat(redirect.getAttribute("page")).isEqualTo("1");
	}

	/** Biên đúng 5 bác sĩ: vừa 1 trang, trang 2 không tồn tại. */
	@Test
	void WB_showVetList_Exactly5() {
		givenVets(5);

		assertThat(controller.showVetList(1, model, redirect)).isEqualTo("vets/vetList");
		assertThat(model.getAttribute("totalPages")).isEqualTo(1);
		assertThat(controller.showVetList(2, new ExtendedModelMap(), new RedirectAttributesModelMap()))
			.isEqualTo("redirect:/vets.html");
	}

	/**
	 * Không có bác sĩ: totalPages = 0 nhưng Math.max(0, 1) = 1, nên trang 1 vẫn hiện
	 * (trống).
	 */
	@Test
	void WB_showVetList_EmptyPage1() {
		givenVets(0);

		assertThat(controller.showVetList(1, model, redirect)).isEqualTo("vets/vetList");
		assertThat(model.getAttribute("totalPages")).isEqualTo(0);
		assertThat((List<?>) model.getAttribute("listVets")).isEmpty();
	}

	/** Không có bác sĩ: trang 2 không hợp lệ, chuyển về trang 1. */
	@Test
	void WB_showVetList_EmptyPage2() {
		givenVets(0);

		assertThat(controller.showVetList(2, model, redirect)).isEqualTo("redirect:/vets.html");
	}

}
