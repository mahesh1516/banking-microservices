package banking.app;

import jakarta.persistence.*;

@Entity
@Table(name="route_inventory")
class RouteEntry {
    @Id String id;
    String publicPath;
    String targetService;
    protected RouteEntry() {}
}
