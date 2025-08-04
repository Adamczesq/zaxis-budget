package pl.adamczesq.ocrbudget.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.adamczesq.ocrbudget.model.Email;

@Repository
public interface EmailRepository extends JpaRepository<Email, Long> {
}