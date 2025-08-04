package pl.adamczesq.ocrbudget;


import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import pl.adamczesq.ocrbudget.config.FileStorageProperties;

@SpringBootApplication
@OpenAPIDefinition(
        info = @Info(
                title = "Moje API",
                version = "1.0"
        ),
        security = {@SecurityRequirement(
                name = "basicAuth"
        )}
)
@SecurityScheme(
        name = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic",
        in = SecuritySchemeIn.HEADER
)
@EnableConfigurationProperties({FileStorageProperties.class})
@EnableJpaRepositories()
public class BudgetApp {

    public static void main(String[] args) {
        SpringApplication.run(BudgetApp.class, args);
    }
}