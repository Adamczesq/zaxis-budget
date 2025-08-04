package pl.adamczesq.ocrbudget.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
    name = "`user`"
)
@Getter @Setter
public class User {
    @Id
    private String login;
    private String password;
    private String activationCode;
    private String status;
    private String lang;
}