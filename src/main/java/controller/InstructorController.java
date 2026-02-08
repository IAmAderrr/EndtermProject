package controller;

import dto.InstructorRequest;
import dto.InstructorResponse;
import service.InstructorService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/instructors")
public class InstructorController {

    private final InstructorService service;

    public InstructorController(InstructorService service) {
        this.service = service;
    }

    @GetMapping
    public List<InstructorResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public InstructorResponse getById(@PathVariable int id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InstructorResponse create(@RequestBody InstructorRequest req) {
        return service.create(req);
    }

    @PutMapping("/{id}")
    public InstructorResponse update(@PathVariable int id, @RequestBody InstructorRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        service.delete(id);
    }
}
