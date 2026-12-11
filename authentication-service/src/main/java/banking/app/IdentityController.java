package banking.app;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
class IdentityController {
    private final IdentityService service;

    IdentityController(IdentityService service) {
        this.service = service;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    IdentityDtos.Registration register(@Valid @RequestBody IdentityDtos.Credentials input) {
        return service.register(input, "CUSTOMER");
    }

    @PostMapping("/login")
    IdentityDtos.Token login(@Valid @RequestBody IdentityDtos.Credentials input) {
        return service.login(input);
    }
}
