package lk.ijse.cmjd.ResearchTracker.project;

import lk.ijse.cmjd.ResearchTracker.user.User;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@Table(name = "projects")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Project {
    @Id
    private String id = UUID.randomUUID().toString();

    private String title;

    @Column(length = 2000)
    private String summary;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PLANNING;

    @ManyToOne
    @JoinColumn(name = "pi_id")
    private User pi;

    private String tags; // comma separated

    private LocalDate startDate;
    private LocalDate endDate;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
