package banking.app;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
class RouteService {
    private final RouteRepository routes;
    RouteService(RouteRepository routes) { this.routes=routes; }

    List<RouteDtos.View> inventory() {
        return routes.findAll(Sort.by("id")).stream()
            .map(r -> new RouteDtos.View(r.id,r.publicPath,r.targetService)).toList();
    }
}
