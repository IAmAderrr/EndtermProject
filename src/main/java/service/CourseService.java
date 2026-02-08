package service;

import dto.CourseRequest;
import dto.CourseResponse;
import dto.InstructorResponse;
import model.*;
import patterns.builder.CourseBuilder;
import repository.CourseRepository;
import repository.InstructorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepo;
    private final InstructorRepository instructorRepo;

    public CourseService(CourseRepository courseRepo, InstructorRepository instructorRepo) {
        this.courseRepo = courseRepo;
        this.instructorRepo = instructorRepo;
    }

    public List<CourseResponse> getAll() {
        return courseRepo.findAll().stream().map(this::toResponse).toList();
    }

    public CourseResponse getById(int id) {
        return toResponse(courseRepo.findById(id));
    }

    public CourseResponse create(CourseRequest req) {
        Instructor inst = null;
        if (req.instructorId() != null) {
            inst = instructorRepo.findById(req.instructorId());
        }

        CourseType type = CourseType.fromDb(req.type());
        Course course = new CourseBuilder()
                .name(req.name())
                .price(req.price())
                .type(type)
                .instructor(inst)
                .videoHours(req.videoHours())
                .liveSessions(req.liveSessions())
                .build();

        return toResponse(courseRepo.create(course));
    }

    public CourseResponse update(int id, CourseRequest req) {
        Instructor inst = null;
        if (req.instructorId() != null) {
            inst = instructorRepo.findById(req.instructorId());
        }

        CourseType type = CourseType.fromDb(req.type());
        Course course = new CourseBuilder()
                .id(id)
                .name(req.name())
                .price(req.price())
                .type(type)
                .instructor(inst)
                .videoHours(req.videoHours())
                .liveSessions(req.liveSessions())
                .build();

        return toResponse(courseRepo.update(id, course));
    }

    public void delete(int id) {
        courseRepo.delete(id);
    }

    private CourseResponse toResponse(Course c) {
        InstructorResponse instructor = null;
        if (c.getInstructor() != null) {
            instructor = new InstructorResponse(c.getInstructor().getId(), c.getInstructor().getName());
        }
        Integer videoHours = c instanceof VideoCourse vc ? vc.getVideoHours() : null;
        Integer liveSessions = c instanceof LiveCourse lc ? lc.getLiveSessions() : null;
        return new CourseResponse(
                c.getId(),
                c.getName(),
                c.getPrice(),
                c.getCourseType(),
                instructor,
                videoHours,
                liveSessions,
                c.calculateFinalPrice()
        );
    }
}
