package patterns.builder;

import model.Course;
import model.CourseType;
import model.Instructor;
import patterns.factory.CourseFactory;

/**
 * Builder Pattern: constructs complex Course objects with optional fields.
 */
public class CourseBuilder {

    private int id;
    private String name;
    private double price;
    private CourseType type;
    private Instructor instructor;
    private Integer videoHours;
    private Integer liveSessions;

    private final CourseFactory factory = new CourseFactory();

    public CourseBuilder id(int id) {
        this.id = id;
        return this;
    }

    public CourseBuilder name(String name) {
        this.name = name;
        return this;
    }

    public CourseBuilder price(double price) {
        this.price = price;
        return this;
    }

    public CourseBuilder type(CourseType type) {
        this.type = type;
        return this;
    }

    public CourseBuilder instructor(Instructor instructor) {
        this.instructor = instructor;
        return this;
    }

    public CourseBuilder videoHours(Integer videoHours) {
        this.videoHours = videoHours;
        return this;
    }

    public CourseBuilder liveSessions(Integer liveSessions) {
        this.liveSessions = liveSessions;
        return this;
    }

    public Course build() {
        if (type == null) {
            throw new IllegalArgumentException("Course type is required");
        }
        return factory.create(id, name, price, type, instructor, videoHours, liveSessions);
    }
}
