package banking.app;

import java.util.UUID;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="account-service", configuration=FeignErrors.class)
interface AccountClient {
    @GetMapping("/internal/accounts/{id}")
    AccountInfo lookup(@PathVariable("id") UUID id, @RequestHeader("Authorization") String bearer,
                       @RequestHeader("X-Internal-Token") String token);
    @GetMapping("/internal/accounts/{id}/owned")
    AccountInfo owned(@PathVariable("id") UUID id, @RequestHeader("Authorization") String bearer,
                      @RequestHeader("X-Internal-Token") String token);
    record AccountInfo(UUID id, UUID owner, String currency) {}
}
