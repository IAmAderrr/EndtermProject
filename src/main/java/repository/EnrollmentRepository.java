package repository;

import exception.DatabaseOperationException;
import exception.ResourceNotFoundException;
import model.Enrollment;
import patterns.builder.EnrollmentBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class EnrollmentRepository {

    private final JdbcTemplate jdbc;
    private final CourseRepository courseRepository;
    private final RowMapper<Enrollment> mapper;

    public EnrollmentRepository(JdbcTemplate jdbc, CourseRepository courseRepository) {
        this.jdbc = jdbc;
        this.courseRepository = courseRepository;

        // ✅ mapper created AFTER courseRepository is assigned
        this.mapper = (rs, rowNum) -> new EnrollmentBuilder()
                .id(rs.getInt("id"))
                .studentId(rs.getInt("student_id"))
                .course(this.courseRepository.findById(rs.getInt("course_id")))
                .build();
    }

    public List<Enrollment> findAll() {
        return jdbc.query("SELECT id, student_id, course_id FROM enrollments ORDER BY id", mapper);
    }

    public Enrollment findById(int id) {
        List<Enrollment> list = jdbc.query(
                "SELECT id, student_id, course_id FROM enrollments WHERE id=?",
                mapper,
                id
        );
        if (list.isEmpty()) throw new ResourceNotFoundException("Enrollment not found: " + id);
        return list.get(0);
    }

    public Enrollment create(int studentId, int courseId) {
        try {
            var course = courseRepository.findById(courseId);

            KeyHolder kh = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO enrollments(student_id, course_id) VALUES(?,?)",
                        Statement.RETURN_GENERATED_KEYS
                );
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                return ps;
            }, kh);

            Number key = kh.getKey();
            int id = key != null ? key.intValue() : 0;
            return new EnrollmentBuilder().id(id).studentId(studentId).course(course).build();
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to create enrollment", e);
        }
    }

    public Enrollment update(int id, int studentId, int courseId) {
        var course = courseRepository.findById(courseId);

        int rows = jdbc.update(
                "UPDATE enrollments SET student_id=?, course_id=? WHERE id=?",
                studentId, courseId, id
        );
        if (rows == 0) throw new ResourceNotFoundException("Enrollment not found: " + id);

        return new EnrollmentBuilder().id(id).studentId(studentId).course(course).build();
    }

    public void delete(int id) {
        int rows = jdbc.update("DELETE FROM enrollments WHERE id=?", id);
        if (rows == 0) throw new ResourceNotFoundException("Enrollment not found: " + id);
    }
}
