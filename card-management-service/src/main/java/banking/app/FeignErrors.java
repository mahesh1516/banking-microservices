package banking.app;

import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class FeignErrors {
    @Bean
    ErrorDecoder upstreamErrors() {
        return (method, response) -> {
            int code = response.status();
            if (code == 400 || code == 403 || code == 404 || code == 409 || code == 422) {
                return new ResponseStatusException(HttpStatus.valueOf(code), "Downstream rejected the request");
            }
            return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Downstream service unavailable");
        };
    }
}
