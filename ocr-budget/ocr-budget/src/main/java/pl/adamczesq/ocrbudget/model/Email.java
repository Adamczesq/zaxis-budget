package pl.adamczesq.ocrbudget.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "`EMAIL`"
)
@Getter @Setter
public class Email {
    @Id
    @GeneratedValue(
        strategy = GenerationType.AUTO
    )
    private Long id;
    private LocalDateTime sentTime;
    private String addressTo;
    @Lob
    private String content;
    private String subject;
    private String attachmentURL;
    private String carbonCopy;
    private String blindCarbonCopy;
    private String emailFooter;
    private String fileName;

    public Email(String to, String subject, String content) {
        this.addressTo = to;
        this.subject = subject;
        this.content = content;
    }

    public Email() {
    }
}