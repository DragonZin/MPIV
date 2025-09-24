package com.mpiv.mpiv.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.mpiv.mpiv.models.UserAccount;
import com.mpiv.mpiv.repositories.UserAccountRepository;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createUserIfNotExists("admin", "admin123", "ADMIN");
        createUserIfNotExists("operador", "operador123", "USER");
    }

    private void createUserIfNotExists(String username, String rawPassword, String role) {
        if (userAccountRepository.existsByUsername(username)) {
            return;
        }

        UserAccount userAccount = new UserAccount();
        userAccount.setUsername(username);
        userAccount.setPassword(passwordEncoder.encode(rawPassword));
        userAccount.setRole(role);
        userAccountRepository.save(userAccount);
    }
}
