package banking.app;

import java.util.List;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
class ProjectionController {
    private final ProjectionService service;
    ProjectionController(ProjectionService service) { this.service=service; }

    @GetMapping
    List<ProjectionDtos.Entry> list(@AuthenticationPrincipal Jwt jwt,
                                    @RequestParam(required=false) UUID accountId) {
        return service.list(Access.subject(jwt),accountId);
    }
}
