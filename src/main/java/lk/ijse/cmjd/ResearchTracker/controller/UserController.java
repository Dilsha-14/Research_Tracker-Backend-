package lk.ijse.cmjd.ResearchTracker.controller;

import lk.ijse.cmjd.ResearchTracker.user.*;
import lk.ijse.cmjd.ResearchTracker.common.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired private UserRepository repo;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> list() { return repo.findAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public User get(@PathVariable String id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User","id",id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable String id){
        var u = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User","id",id));
        repo.delete(u);
        return ResponseEntity.noContent().build();
    }
}
