package lk.ijse.cmjd.ResearchTracker.document;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, String> {
    List<Document> findByProjectId(String projectId);
}
