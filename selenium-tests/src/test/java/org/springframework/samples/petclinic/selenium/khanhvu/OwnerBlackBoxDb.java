package org.springframework.samples.petclinic.selenium.khanhvu;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Read-only MySQL JDBC verifier for UC03/UC04 black-box tests. Inspects persisted rows in
 * the {@code owners} table without mutating database state.
 *
 * @author Khanh Vu
 */
final class OwnerBlackBoxDb {

	record OwnerRow(int id, String firstName, String lastName, String address, String city, String telephone) {
	}

	private Connection openConnection() throws SQLException {
		String url = System.getProperty("dbUrl", "jdbc:mysql://localhost:3306/petclinic");
		String user = System.getProperty("dbUser", "petclinic");
		String password = System.getProperty("dbPassword", "petclinic");
		return DriverManager.getConnection(url, user, password);
	}

	List<OwnerRow> allOwners() {
		String sql = "SELECT id, first_name, last_name, address, city, telephone FROM owners ORDER BY id";
		List<OwnerRow> rows = new ArrayList<>();
		try (Connection connection = openConnection();
				Statement statement = connection.createStatement();
				ResultSet rs = statement.executeQuery(sql)) {
			while (rs.next()) {
				rows.add(mapRow(rs));
			}
		}
		catch (SQLException ex) {
			throw new IllegalStateException("Cannot read owners table from MySQL", ex);
		}
		return rows;
	}

	Optional<OwnerRow> findById(int ownerId) {
		String sql = "SELECT id, first_name, last_name, address, city, telephone FROM owners WHERE id = ?";
		try (Connection connection = openConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setInt(1, ownerId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
			}
		}
		catch (SQLException ex) {
			throw new IllegalStateException("Cannot query owner id=" + ownerId + " from MySQL", ex);
		}
	}

	int countIdenticalOwners(String firstName, String lastName, String address, String city, String telephone) {
		String sql = "SELECT COUNT(*) FROM owners "
				+ "WHERE LOWER(TRIM(first_name)) = LOWER(TRIM(?)) "
				+ "AND LOWER(TRIM(last_name)) = LOWER(TRIM(?)) "
				+ "AND LOWER(TRIM(address)) = LOWER(TRIM(?)) "
				+ "AND LOWER(TRIM(city)) = LOWER(TRIM(?)) "
				+ "AND TRIM(telephone) = TRIM(?)";
		try (Connection connection = openConnection(); PreparedStatement ps = connection.prepareStatement(sql)) {
			ps.setString(1, firstName);
			ps.setString(2, lastName);
			ps.setString(3, address);
			ps.setString(4, city);
			ps.setString(5, telephone);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? rs.getInt(1) : 0;
			}
		}
		catch (SQLException ex) {
			throw new IllegalStateException("Cannot count identical owners from MySQL", ex);
		}
	}

	private static OwnerRow mapRow(ResultSet rs) throws SQLException {
		return new OwnerRow(rs.getInt("id"), rs.getString("first_name"), rs.getString("last_name"),
				rs.getString("address"), rs.getString("city"), rs.getString("telephone"));
	}

}
