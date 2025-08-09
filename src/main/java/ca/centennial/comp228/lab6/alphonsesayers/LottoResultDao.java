package ca.centennial.comp228.lab6.alphonsesayers;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class LottoResultDao {

    
    public void initSchema() {
        String ddl = "CREATE TABLE IF NOT EXISTS lotto_results (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "run_number INT NOT NULL, " +
                "numbers VARCHAR(255) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        try (Connection c = Database.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate(ddl);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    public void insert(LottoResult result) {
        String sql = "INSERT INTO lotto_results (run_number, numbers) VALUES (?, ?)";
        String csv = result.getNumbers().stream().map(String::valueOf).collect(Collectors.joining(","));
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, result.getRunNumber());
            ps.setString(2, csv);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) result.setId(rs.getInt(1));
            }
            try (PreparedStatement ps2 = c.prepareStatement("SELECT created_at FROM lotto_results WHERE id=?")) {
                ps2.setInt(1, result.getId());
                try (ResultSet rs2 = ps2.executeQuery()) {
                    if (rs2.next()) result.setCreatedAt(rs2.getTimestamp(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    
    public List<LottoResult> findAll() {
        List<LottoResult> out = new ArrayList<>();
        String sql = "SELECT id, run_number, numbers, created_at FROM lotto_results ORDER BY id";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                int runNumber = rs.getInt("run_number");
                String numbersCsv = rs.getString("numbers");
                Timestamp ts = rs.getTimestamp("created_at");

                List<Integer> nums = Arrays.stream(numbersCsv.split(","))
                        .filter(s -> !s.isBlank())
                        .map(Integer::parseInt)
                        .toList();

                LottoResult r = new LottoResult(runNumber, nums);
                r.setId(id);
                r.setCreatedAt(ts);
                out.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return out;
    }
}
