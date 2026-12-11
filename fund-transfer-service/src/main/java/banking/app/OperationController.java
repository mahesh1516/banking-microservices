package banking.app;

import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
class OperationController {
    private final OperationService service;
    OperationController(OperationService service) { this.service=service; }

    @PostMapping
    OperationDtos.View execute(@AuthenticationPrincipal Jwt jwt,@RequestHeader("Idempotency-Key") String key,
                               @Valid @RequestBody OperationDtos.Request input) {
        return service.execute(jwt,key,input);
    }

    @GetMapping("/{id}")
    OperationDtos.View get(@AuthenticationPrincipal Jwt jwt,@PathVariable UUID id) {
        return service.get(jwt,id);
    }
}
