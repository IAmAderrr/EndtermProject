package repository;

import exception.DatabaseOperationException;
import exception.ResourceNotFoundException;
import model.*;
import patterns.factory.CourseFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class CourseRepository {

    private final JdbcTemplate jdbc;
    private final InstructorRepository instructorRepository;
    private final CourseFactory factory = new CourseFactory();

    public CourseRepository(JdbcTemplate jdbc, InstructorRepository instructorRepository) {
        this.jdbc = jdbc;
        this.instructorRepository = instructorRepository;
    }

    private final RowMapper<Course> MAPPER = (rs, rowNum) -> {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        double price = rs.getDouble("price");
        CourseType type = CourseType.fromDb(rs.getString("type"));
        int instructorId = rs.getInt("instructor_id");
        Instructor instructor = rs.wasNull() ? null : new Instructor(instructorId, rs.getString("instructor_name"));
        Integer videoHours = (Integer) rs.getObject("video_hours");
        Integer liveSessions = (Integer) rs.getObject("live_sessions");
        return factory.create(id, name, price, type, instructor, videoHours, liveSessions);
    };

    public List<Course> findAll() {
        return jdbc.query(
                "SELECT c.*, i.name AS instructor_name " +
                        "FROM courses c LEFT JOIN instructors i ON c.instructor_id=i.id ORDER BY c.id",
                MAPPER
        );
    }

    public Course findById(int id) {
        List<Course> list = jdbc.query(
                "SELECT c.*, i.name AS instructor_name " +
                        "FROM courses c LEFT JOIN instructors i ON c.instructor_id=i.id WHERE c.id=?",
                MAPPER,
                id
        );
        if (list.isEmpty()) throw new ResourceNotFoundException("Course not found: " + id);
        return list.get(0);
    }

    public Course create(Course course) {
        try {
            KeyHolder kh = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO courses(name, price, type, instructor_id, video_hours, live_sessions) VALUES(?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS
                );
                ps.setString(1, course.getName());
                ps.setDouble(2, course.getPrice());
                ps.setString(3, course.getCourseType());
                if (course.getInstructor() == null) {
                    ps.setObject(4, null);
                } else {
                    ps.setInt(4, course.getInstructor().getId());
                }

                // subtype specific fields
                Integer videoHours = null;
                Integer liveSessions = null;
                if (course instanceof VideoCourse vc) videoHours = vc.getVideoHours();
                if (course instanceof LiveCourse lc) liveSessions = lc.getLiveSessions();
                ps.setObject(5, videoHours);
                ps.setObject(6, liveSessions);
                return ps;
            }, kh);

            Number key = kh.getKey();
            int id = key != null ? key.intValue() : 0;
            Instructor inst = course.getInstructor();
            if (inst != null) {
                // Ensure we have a fully-loaded instructor if only id was provided
                inst = instructorRepository.findById(inst.getId());
            }
            Integer videoHours = course instanceof VideoCourse vc ? vc.getVideoHours() : null;
            Integer liveSessions = course instanceof LiveCourse lc ? lc.getLiveSessions() : null;
            return factory.create(id, course.getName(), course.getPrice(),
                    CourseType.fromDb(course.getCourseType()), inst, videoHours, liveSessions);
        } catch (Exception e) {
            throw new DatabaseOperationException("Failed to create course", e);
        }
    }

    public Course update(int id, Course course) {
        int rows = jdbc.update(
                "UPDATE courses SET name=?, price=?, type=?, instructor_id=?, video_hours=?, live_sessions=? WHERE id=?",
                course.getName(),
                course.getPrice(),
                course.getCourseType(),
                course.getInstructor() == null ? null : course.getInstructor().getId(),
                course instanceof VideoCourse vc ? vc.getVideoHours() : null,
                course instanceof LiveCourse lc ? lc.getLiveSessions() : null,
                id
        );
        if (rows == 0) throw new ResourceNotFoundException("Course not found: " + id);
        return findById(id);
    }

    public void delete(int id) {
        int rows = jdbc.update("DELETE FROM courses WHERE id=?", id);
        if (rows == 0) throw new ResourceNotFoundException("Course not found: " + id);
    }
}
