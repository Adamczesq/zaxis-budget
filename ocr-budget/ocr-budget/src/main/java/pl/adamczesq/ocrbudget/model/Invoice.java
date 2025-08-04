package pl.adamczesq.ocrbudget.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import pl.adamczesq.ocrbudget.converter.StringSetConverter;

@Entity
@Table(name = "`INVOICE`")
@Getter @Setter
public class Invoice implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String status;
    private String creatorTaxId;
    private String creatorName;
    private String invoiceNumber;
    private String invoiceType;
    private String sellerName;
    private String sellerTaxId;
    private String sellerAddress1;
    private String sellerAddress2;
    private String sellerCity;
    private String sellerPostcode;
    private String sellerCountry;
    private String sellerIban;
    private String sellerEmail;
    private String buyerName;
    private String buyerTaxId;
    private String buyerAddress1;
    private String buyerAddress2;
    private String buyerCity;
    private String buyerPostcode;
    private String buyerCountry;
    private String buyerEmail;
    private String formOfPayment;
    private String costCategory;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate saleDate;
    private LocalDate dateOfPayment;
    @Convert(converter = StringSetConverter.class)
    private Set<String> markers = new HashSet();
    @OneToMany(mappedBy = "invoice", cascade = {CascadeType.ALL}, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<InvoiceItem> items = new HashSet();
    @OneToMany(mappedBy = "invoice", cascade = {CascadeType.ALL}, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<InvoiceSummary> summary = new HashSet();
    @Convert(converter = StringSetConverter.class)
    private Set<String> tags = new HashSet();
    private Double totalNet;
    private Double totalGross;
    private Double totalTax;
    private String currency;
    private String invoiceNotes;
    private String fileKey;
    private String imageKey;
    @UpdateTimestamp
    private LocalDateTime updateTimeStamp;
    @CreationTimestamp
    private LocalDateTime createTimeStamp;
    private String category;
    private Double exchangeRate;

    public Invoice() {
    }

    public void addItem(InvoiceItem item) {
        this.items.add(item);
        item.setInvoice(this);
    }

    public void addSummary(InvoiceSummary summaryItem) {
        this.summary.add(summaryItem);
        summaryItem.setInvoice(this);
    }

    public void removeItem(InvoiceItem item) {
        this.items.remove(item);
        item.setInvoice((Invoice)null);
    }

    public void removeSummary(InvoiceSummary summary) {
        this.summary.remove(summary);
        summary.setInvoice((Invoice)null);
    }
}