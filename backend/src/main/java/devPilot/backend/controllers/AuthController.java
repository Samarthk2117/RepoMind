package devPilot.backend.controllers;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import devPilot.backend.dto.UserResponse;
import devPilot.backend.entity.User;
import devPilot.backend.security.AppUserPrincipal;
import devPilot.backend.security.CurrentUser;
import devPilot.backend.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final CurrentUser currentUser;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody Credentials body, HttpServletRequest request) {
        User user = userService.register(body == null ? null : body.username(),
                body == null ? null : body.password());
        establishSession(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(user));
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestBody Credentials body, HttpServletRequest request) {
        User user = userService.authenticate(body == null ? null : body.username(),
                body == null ? null : body.password());
        establishSession(user, request);
        return ResponseEntity.ok(toResponse(user));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {
        return ResponseEntity.ok(toResponse(currentUser.require().getUser()));
    }

    @PutMapping("/github-token")
    public ResponseEntity<UserResponse> saveGithubToken(@RequestBody GithubTokenRequest body) {
        UUID userId = currentUser.require().getId();
        User user = userService.saveGithubToken(userId, body == null ? null : body.token());
        return ResponseEntity.ok(toResponse(user));
    }

    private static void establishSession(User user, HttpServletRequest request) {
        request.getSession(true);
        request.changeSessionId();
        AppUserPrincipal principal = new AppUserPrincipal(user);
        var authentication = new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        request.getSession(true).setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getDisplayName(),
                user.getAvatarUrl(), user.getAccessToken() != null && !user.getAccessToken().isBlank());
    }

    public record Credentials(String username, String password) {}
    public record GithubTokenRequest(String token) {}
}
