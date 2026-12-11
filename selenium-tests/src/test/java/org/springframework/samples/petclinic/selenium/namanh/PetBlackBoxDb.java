package org.springframework.samples.petclinic.selenium.namanh;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Đọc trạng thái lưu qua giao diện SQL công khai của MySQL; không sửa dữ liệu. */
final class PetBlackBoxDb {

	record PetRow(int id, String name, LocalDate birthDate, String type, int ownerId) {
	}

	List<PetRow> allPets() {
		String url = System.getProperty("dbUrl", "jdbc:mysql://localhost:3306/petclinic");
		String user = System.getProperty("dbUser", "petclinic");
		String password = System.getProperty("dbPassword", "petclinic");
		String sql = "SELECT p.id, p.name, p.birth_date, t.name AS type_name, p.owner_id "
				+ "FROM pets p JOIN types t ON t.id = p.type_id ORDER BY p.id";
		List<PetRow> rows = new ArrayList<>();
		try (Connection connection = DriverManager.getConnection(url, user, password);
				Statement statement = connection.createStatement();
				ResultSet result = statement.executeQuery(sql)) {
			while (result.next()) {
				Date birthDate = result.getDate("birth_date");
				rows.add(new PetRow(result.getInt("id"), result.getString("name"),
					birthDate == null ? null : birthDate.toLocalDate(), result.getString("type_name"),
					result.getInt("owner_id")));
			}
		}
		catch (SQLException ex) {
			throw new IllegalStateException("Không đọc được dữ liệu thú từ MySQL: " + url, ex);
		}
		return rows;
	}

}
