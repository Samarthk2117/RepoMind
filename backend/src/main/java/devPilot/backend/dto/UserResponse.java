package devPilot.backend.dto;

import java.util.UUID;

public record UserResponse(
    UUID id,
    String username,
    String displayName,
    String avatarUrl,
    boolean githubConnected
) {

  
}
