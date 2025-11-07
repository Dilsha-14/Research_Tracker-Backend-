package lk.ijse.cmjd.ResearchTracker.controller;

import lk.ijse.cmjd.ResearchTracker.milestone.*;
import lk.ijse.cmjd.ResearchTracker.project.ProjectRepository;
import lk.ijse.cmjd.ResearchTracker.common.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class MilestoneController {
    @Autowired private MilestoneRepository repo;
    @Autowired private ProjectRepository projectRepository;

    @GetMapping("/api/projects/{projectId}/milestones")
    public List<Milestone> list(@PathVariable String projectId){
        return repo.findByProjectId(projectId);
    }

    @PostMapping("/api/projects/{projectId}/milestones")
    @PreAuthorize("hasAnyRole('ADMIN','PI','MEMBER')")
    public ResponseEntity<Milestone> create(@PathVariable String projectId, @RequestBody Milestone m){
        var proj = projectRepository.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
        m.setProject(proj);
        Milestone saved = repo.save(m);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/api/milestones/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PI','MEMBER')")
    public Milestone update(@PathVariable String id, @RequestBody Milestone update){
        Milestone m = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Milestone", "id", id));
        m.setTitle(update.getTitle());
        m.setDescription(update.getDescription());
        m.setDueDate(update.getDueDate());
        m.setIsCompleted(update.getIsCompleted());
        return repo.save(m);
    }

    @DeleteMapping("/api/milestones/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PI')")
    public ResponseEntity<?> delete(@PathVariable String id){
        Milestone m = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Milestone", "id", id));
        repo.delete(m);
        return ResponseEntity.noContent().build();
    }
}
