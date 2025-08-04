package pl.adamczesq.ocrbudget.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.adamczesq.ocrbudget.model.Invoice;

import java.util.List;


@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, String> {
    List<Invoice> findByStatus(String status);

    List<Invoice> findByCreatorName(String creatorName);
}