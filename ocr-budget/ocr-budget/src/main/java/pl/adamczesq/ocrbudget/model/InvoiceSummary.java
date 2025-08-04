package pl.adamczesq.ocrbudget.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "`invoice_summary`"
)
@Getter @Setter
public class InvoiceSummary {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String vatRate;
    private Double vatValue = 0.0;
    private Double netValue = 0.0;
    private Double grossValue = 0.0;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    public InvoiceSummary() {
    }
}