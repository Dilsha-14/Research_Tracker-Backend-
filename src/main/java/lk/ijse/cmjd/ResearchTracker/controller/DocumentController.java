package lk.ijse.cmjd.ResearchTracker.controller;

import lk.ijse.cmjd.ResearchTracker.document.*;
import lk.ijse.cmjd.ResearchTracker.project.ProjectRepository;
import lk.ijse.cmjd.ResearchTracker.common.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class DocumentController {
    @Autowired private DocumentRepository repo;
    @Autowired private ProjectRepository projectRepo;

    @GetMapping("/api/projects/{projectId}/documents")
    public List<Document> list(@PathVariable String projectId){
        return repo.findByProjectId(projectId);
    }

    @PostMapping("/api/projects/{projectId}/documents")
    @PreAuthorize("hasAnyRole('ADMIN','PI','MEMBER')")
    public ResponseEntity<Document> create(@PathVariable String projectId, @RequestBody Document doc){
        var proj = projectRepo.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("Project", "id", projectId));
        doc.setProject(proj);
        Document saved = repo.save(doc);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @DeleteMapping("/api/documents/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PI')")
    public ResponseEntity<?> delete(@PathVariable String id){
        Document d = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Document", "id", id));
        repo.delete(d);
        return ResponseEntity.noContent().build();
    }
}