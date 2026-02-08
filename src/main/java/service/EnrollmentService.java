package service;

import dto.CourseResponse;
import dto.EnrollmentRequest;
import dto.EnrollmentResponse;
import model.Enrollment;
import repository.EnrollmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository repo;
    private final CourseService courseService;

    public EnrollmentService(EnrollmentRepository repo, CourseService courseService) {
        this.repo = repo;
        this.courseService = courseService;
    }

    public List<EnrollmentResponse> getAll() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    public EnrollmentResponse getById(int id) {
        return toResponse(repo.findById(id));
    }

    public EnrollmentResponse create(EnrollmentRequest req) {
        return toResponse(repo.create(req.studentId(), req.courseId()));
    }

    public EnrollmentResponse update(int id, EnrollmentRequest req) {
        return toResponse(repo.update(id, req.studentId(), req.courseId()));
    }

    public void delete(int id) {
        repo.delete(id);
    }

    private EnrollmentResponse toResponse(Enrollment e) {
        CourseResponse course = courseService.getById(e.getCourse().getId());
        return new EnrollmentResponse(e.getId(), e.getStudentId(), course, e.calculateFinalPrice());
    }
}
