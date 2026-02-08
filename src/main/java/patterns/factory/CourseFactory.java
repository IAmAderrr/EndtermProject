package patterns.factory;

import model.Course;
import model.CourseType;
import model.Instructor;
import model.LiveCourse;
import model.VideoCourse;

/**
 * Factory Pattern: creates concrete Course subclasses while returning the base type (Course).
 */
public class CourseFactory {

    public Course create(int id,
                         String name,
                         double price,
                         CourseType type,
                         Instructor instructor,
                         Integer videoHours,
                         Integer liveSessions) {
        return switch (type) {
            case VIDEO -> new VideoCourse(id, name, price, instructor, videoHours != null ? videoHours : 0);
            case LIVE -> new LiveCourse(id, name, price, instructor, liveSessions != null ? liveSessions : 0);
        };
    }
}
