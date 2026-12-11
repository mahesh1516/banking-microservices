package banking.app;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name="transaction-service",configuration=FeignErrors.class)
interface LedgerClient {
    @PostMapping("/internal/transactions/transfer")
    OperationDtos.LedgerReceipt post(@RequestHeader("Authorization") String bearer,
        @RequestHeader("X-Internal-Token") String token,@RequestHeader("Idempotency-Key") String key,
        @RequestBody OperationDtos.LedgerRequest request);
}
