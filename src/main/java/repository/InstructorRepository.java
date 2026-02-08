package repository;

import exception.DatabaseOperationException;
import exception.DuplicateResourceException;
import exception.ResourceNotFoundException;
import model.Instructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class InstructorRepository {

    private final JdbcTemplate jdbc;

    public InstructorRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Instructor> MAPPER = (rs, rowNum) ->
            new Instructor(rs.getInt("id"), rs.getString("name"));

    public List<Instructor> findAll() {
        return jdbc.query("SELECT id, name FROM instructors ORDER BY id", MAPPER);
    }

    public Instructor findById(int id) {
        List<Instructor> list = jdbc.query("SELECT id, name FROM instructors WHERE id=?", MAPPER, id);
        if (list.isEmpty()) throw new ResourceNotFoundException("Instructor not found: " + id);
        return list.get(0);
    }

    public Instructor create(String name) {
        try {
            KeyHolder kh = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO instructors(name) VALUES(?)",
                        Statement.RETURN_GENERATED_KEYS
                );
                ps.setString(1, name);
                return ps;
            }, kh);

            Number key = kh.getKey();
            int id = key != null ? key.intValue() : 0;
            return new Instructor(id, name);
        } catch (Exception e) {
            String m = e.getMessage() != null ? e.getMessage().toUpperCase() : "";
            if (m.contains("UNIQUE") || m.contains("CONSTRAINT")) {
                throw new DuplicateResourceException("Instructor name already exists");
            }
            throw new DatabaseOperationException("Failed to create instructor", e);
        }
    }

    public Instructor update(int id, String name) {
        int rows = jdbc.update("UPDATE instructors SET name=? WHERE id=?", name, id);
        if (rows == 0) throw new ResourceNotFoundException("Instructor not found: " + id);
        return new Instructor(id, name);
    }

    public void delete(int id) {
        int rows = jdbc.update("DELETE FROM instructors WHERE id=?", id);
        if (rows == 0) throw new ResourceNotFoundException("Instructor not found: " + id);
    }
}
