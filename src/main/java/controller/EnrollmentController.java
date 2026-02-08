package controller;

import dto.EnrollmentRequest;
import dto.EnrollmentResponse;
import service.EnrollmentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @GetMapping
    public List<EnrollmentResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public EnrollmentResponse getById(@PathVariable int id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse create(@RequestBody EnrollmentRequest req) {
        return service.create(req);
    }

    @PutMapping("/{id}")
    public EnrollmentResponse update(@PathVariable int id, @RequestBody EnrollmentRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        service.delete(id);
    }
}
