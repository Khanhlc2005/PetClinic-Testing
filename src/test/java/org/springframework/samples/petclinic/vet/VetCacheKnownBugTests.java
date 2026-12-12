package org.springframework.samples.petclinic.vet;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Tái hiện điểm nghi lỗi "danh sách bác sĩ bị cache" (FR-08-07, quyết định D5 của SRS)
 * trên H2. Mặc định bị bỏ qua để không làm đỏ build khi nhóm chưa chốt D5; chạy bằng
 * {@code ./mvnw test -DrunKnownBugs=true -Dtest=VetCacheKnownBugTests}.
 */
@SpringBootTest
@EnabledIfSystemProperty(named = "runKnownBugs", matches = "true")
class VetCacheKnownBugTests {

	@Autowired
	private VetRepository vets;

	@Autowired
	private JdbcTemplate jdbc;

	/**
	 * Lần gọi đầu nạp cache; sau đó thêm một bác sĩ bằng SQL; theo FR-08-07 lần gọi sau
	 * phải thấy bác sĩ mới. Bác sĩ thử được xóa lại ở cuối.
	 */
	@Test
	void KB_vetCache_newVetIsVisible() {
		int before = vets.findAll().size();
		jdbc.update("INSERT INTO vets (first_name, last_name) VALUES ('TrgProbe', 'CacheProbe')");
		try {
			assertThat(vets.findAll()).as("vets after inserting one by SQL").hasSize(before + 1);
		}
		finally {
			jdbc.update("DELETE FROM vets WHERE last_name = 'CacheProbe'");
		}
	}

}
