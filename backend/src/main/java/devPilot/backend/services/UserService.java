package devPilot.backend.services;

import java.util.UUID;

import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;

import devPilot.backend.entity.User;
import devPilot.backend.exceptions.BadRequestException;
import devPilot.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    public final UserRepository userRepository;
    public final TextEncryptor tokenEncryptor;
    
    @Value("${app.github.username:local-user}")
    private String githubUsername;

    @Value("${app.github.token:}")
    private String githubToken;

    @Transactional
    public User localUser() {
        User user = userRepository.findFirstByOrderByCreatedAtAsc().orElseGet(User::new);
        user.setGithubId(0L);
        user.setGithubUsername(githubUsername);
        user.setDisplayName(githubUsername);
        user.setAvatarUrl(null);
        user.setAccessToken(tokenEncryptor.encrypt(githubToken));
        user.setTokenScopes("repo");
        return userRepository.save(user);
    }
    @Transactional(readOnly = true)
    public User requiredById(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public String decryptAccessToken(User user) {
        String token = user.getAccessToken() == null ? "" : tokenEncryptor.decrypt(user.getAccessToken());
        if (token.isBlank()) {
            throw new BadRequestException("Set GITHUB_TOKEN to enable repository access.");
        }
        return token;
    }

   

}
