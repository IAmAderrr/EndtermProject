package patterns.builder;

import model.Course;
import model.Enrollment;

/**
 * Builder Pattern: constructs Enrollment objects with fluent calls.
 */
public class EnrollmentBuilder {
    private int id;
    private int studentId;
    private Course course;

    public EnrollmentBuilder id(int id) {
        this.id = id;
        return this;
    }

    public EnrollmentBuilder studentId(int studentId) {
        this.studentId = studentId;
        return this;
    }

    public EnrollmentBuilder course(Course course) {
        this.course = course;
        return this;
    }

    public Enrollment build() {
        return new Enrollment(id, studentId, course);
    }
}
