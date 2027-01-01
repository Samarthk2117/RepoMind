package devPilot.backend.services;

import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import devPilot.backend.entity.User;
import devPilot.backend.exceptions.BadRequestException;
import devPilot.backend.exceptions.UnauthorizedException;
import devPilot.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    private static final Pattern USERNAME_PATTERN = Pattern.compile("[a-z0-9._-]{3,32}");

    private final UserRepository userRepository;
    private final TextEncryptor tokenEncryptor;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(String rawUsername, String rawPassword) {
        String username = normalizeUsername(rawUsername);
        validateCredentials(username, rawPassword);
        if (userRepository.findByUsernameIgnoreCase(username).isPresent()) {
            throw new BadRequestException("That username is already in use.");
        }

        User user = User.builder()
                .username(username)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .githubUsername(username)
                .displayName(username)
                .tokenScopes("")
                .build();
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User authenticate(String rawUsername, String rawPassword) {
        String username = rawUsername == null ? "" : rawUsername.trim();
        User user = userRepository.findByUsernameIgnoreCase(username).orElse(null);
        if (user == null || user.getPasswordHash() == null || rawPassword == null
                || !passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new UnauthorizedException("Incorrect username or password.");
        }
        return user;
    }

    @Transactional
    public User saveGithubToken(UUID userId, String token) {
        if (token == null || token.isBlank() || token.length() > 1000) {
            throw new BadRequestException("Enter a valid GitHub personal access token.");
        }
        User user = requiredById(userId);
        user.setAccessToken(tokenEncryptor.encrypt(token.trim()));
        user.setTokenScopes("user-configured");
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User requiredById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public String decryptAccessToken(User user) {
        String token = user.getAccessToken() == null ? "" : tokenEncryptor.decrypt(user.getAccessToken());
        if (token.isBlank()) {
            throw new BadRequestException("Connect a GitHub personal access token in Settings to access repositories.");
        }
        return token;
    }

    private static String normalizeUsername(String rawUsername) {
        return rawUsername == null ? "" : rawUsername.trim().toLowerCase(Locale.ROOT);
    }

    private static void validateCredentials(String username, String password) {
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new BadRequestException(
                    "Username must be 3–32 characters using letters, numbers, dots, underscores, or hyphens.");
        }
        if (password == null || password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException("Password must be at least 12 characters and no more than 72 bytes.");
        }
    }
}
