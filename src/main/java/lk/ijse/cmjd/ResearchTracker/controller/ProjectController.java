package lk.ijse.cmjd.ResearchTracker.controller;

import lk.ijse.cmjd.ResearchTracker.project.*;
import lk.ijse.cmjd.ResearchTracker.user.*;
import lk.ijse.cmjd.ResearchTracker.common.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    @Autowired private ProjectRepository projectRepository;
    @Autowired private UserRepository userRepository;

    @GetMapping
    public List<Project> getAll(){ return projectRepository.findAll(); }

    @GetMapping("/{id}")
    public Project getOne(@PathVariable String id){
        return projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PI')")
    public ResponseEntity<Project> create(@RequestBody Project project){
        // if PI role: ensure the authenticated user is PI or admin (simplify: assume client sets PI id)
        Project saved = projectRepository.save(project);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PI')")
    public Project update(@PathVariable String id, @RequestBody Project update){
        Project p = projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        p.setTitle(update.getTitle());
        p.setSummary(update.getSummary());
        p.setStartDate(update.getStartDate());
        p.setEndDate(update.getEndDate());
        p.setTags(update.getTags());
        p.setUpdatedAt(java.time.LocalDateTime.now());
        p.setStatus(update.getStatus());
        return projectRepository.save(p);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','PI')")
    public Project patchStatus(@PathVariable String id, @RequestParam Status status){
        Project p = projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        p.setStatus(status);
        p.setUpdatedAt(java.time.LocalDateTime.now());
        return projectRepository.save(p);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable String id){
        Project p = projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        projectRepository.delete(p);
        return ResponseEntity.noContent().build();
    }
}
