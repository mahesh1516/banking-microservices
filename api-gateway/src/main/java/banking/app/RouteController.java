package banking.app;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
class RouteController {
    private final RouteService service;
    RouteController(RouteService service) { this.service=service; }
    @GetMapping("/api/platform/routes")
    @PreAuthorize("hasRole('ADMIN')")
    List<RouteDtos.View> routes() { return service.inventory(); }
}
