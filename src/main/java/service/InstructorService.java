package service;

import dto.InstructorRequest;
import dto.InstructorResponse;
import model.Instructor;
import repository.InstructorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InstructorService {

    private final InstructorRepository repo;

    public InstructorService(InstructorRepository repo) {
        this.repo = repo;
    }

    public List<InstructorResponse> getAll() {
        return repo.findAll().stream()
                .map(i -> new InstructorResponse(i.getId(), i.getName()))
                .toList();
    }

    public InstructorResponse getById(int id) {
        Instructor i = repo.findById(id);
        return new InstructorResponse(i.getId(), i.getName());
    }

    public InstructorResponse create(InstructorRequest req) {
        Instructor i = repo.create(req.name());
        return new InstructorResponse(i.getId(), i.getName());
    }

    public InstructorResponse update(int id, InstructorRequest req) {
        Instructor i = repo.update(id, req.name());
        return new InstructorResponse(i.getId(), i.getName());
    }

    public void delete(int id) {
        repo.delete(id);
    }
}
