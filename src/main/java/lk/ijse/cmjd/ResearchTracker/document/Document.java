package lk.ijse.cmjd.ResearchTracker.document;

import jakarta.persistence.*;
import lk.ijse.cmjd.ResearchTracker.project.Project;
import lk.ijse.cmjd.ResearchTracker.user.User;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "documents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Document {
    @Id
    private String id = UUID.randomUUID().toString();

    @ManyToOne
    @JoinColumn(name = "project_id")
    private Project project;

    private String title;

    @Column(length = 2000)
    private String description;

    private String urlOrPath;

    @ManyToOne
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    private LocalDateTime uploadedAt = LocalDateTime.now();
}