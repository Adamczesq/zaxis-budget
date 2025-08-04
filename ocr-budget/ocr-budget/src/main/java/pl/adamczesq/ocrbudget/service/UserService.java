package pl.adamczesq.ocrbudget.service;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.adamczesq.ocrbudget.model.User;
import pl.adamczesq.ocrbudget.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Value("${api.url}")
    private String apiUrl;

    public UserService(final UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public User create(String login) {
        User user = new User();
        user.setLogin(login);
        user.setActivationCode(UUID.randomUUID().toString());
        user.setStatus("INACTIVE");
        this.userRepository.save(user);
        return user;
    }

    public void activate(String code) {
        userRepository.findByActivationCode(code).ifPresent(user -> {
            user.setStatus("ACTIVE");
            userRepository.save(user);
        });
    }

    public void resetPassword(String login) {
        userRepository.findById(login).ifPresent(user -> {
            user.setLogin(login);
            user.setActivationCode(UUID.randomUUID().toString());
            userRepository.save(user);
        });
    }

    public void setPassword(String code, String password) {
        userRepository.findByActivationCode(code).ifPresent(user -> {
            user.setPassword(passwordEncoder.encode(password));
            activate(code);
            userRepository.save(user);
        });
    }
}
