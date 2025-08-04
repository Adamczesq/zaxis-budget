package pl.adamczesq.ocrbudget.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "`invoice_item`"
)
@Getter @Setter
public class InvoiceItem {
    @Id
    @GeneratedValue(
        strategy = GenerationType.AUTO
    )
    private Long id;
    private Integer ordinal;
    private String itemIndex;
    private String description;
    private String classification;
    private String invoiceType;
    private String unit;
    private String qty;
    private Double price = 0.0;
    private Double discount = 0.0;
    private Double discountAmount = 0.0;
    private Double taxAmount = 0.0;
    private String taxLabel;
    private Double total = 0.0;
    private Double totalNet = 0.0;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    public InvoiceItem() {
    }

    @Transient
    @JsonIgnore
    public double getNetValue() {
        return Double.parseDouble(this.qty) * this.price;
    }
}