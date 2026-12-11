package banking.app;

import org.springframework.data.jpa.repository.JpaRepository;
interface RouteRepository extends JpaRepository<RouteEntry,String> {}
