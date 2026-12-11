package banking.app;

import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class OperationService {
    private final JdbcTemplate sql;
    private final OperationRepository operations;
    private final LedgerClient ledger;
    private final String internalToken;

    OperationService(JdbcTemplate sql,OperationRepository operations,LedgerClient ledger,
                     @Value("${bank.security.internal-token}") String internalToken) {
        this.sql=sql;
        this.operations=operations;
        this.ledger=ledger;
        this.internalToken=internalToken;
    }

    OperationDtos.View execute(Jwt jwt,String key,OperationDtos.Request input) {
        if (!key.matches("[A-Za-z0-9._-]{1,80}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid Idempotency-Key");
        }
        if (input.source().equals(input.destination())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid destination");
        }
        UUID owner=Access.subject(jwt);
        // Persist the workflow reference before the remote call. The ledger deduplicates it.
        sql.update("""
            insert into transfer_requests(id,owner,request_key,source,destination,amount,description)
            values (?,?,?,?,?,?,?) on conflict(owner,request_key) do nothing
            """,UUID.randomUUID(),owner,key,input.source(),input.destination(),input.amount(),input.description());
        var row=operations.findByOwnerAndRequestKey(owner,key).orElseThrow();
        if (!row.source.equals(input.source()) || !Objects.equals(row.destination,input.destination())
                || row.amount.compareTo(input.amount())!=0 || !row.description.equals(input.description())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Idempotency key payload differs");
        }
        if (row.posting==null) {
            var receipt=ledger.post("Bearer "+jwt.getTokenValue(),internalToken,row.id.toString(),
                new OperationDtos.LedgerRequest(row.source,row.destination,row.amount));
            sql.update("update transfer_requests set posting=? where id=? and posting is null",receipt.id(),row.id);
            row.posting=receipt.id();
        }
        return OperationDtos.View.from(row);
    }

    OperationDtos.View get(Jwt jwt,UUID id) {
        var row=operations.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Operation not found"));
        Access.owner(jwt,row.owner);
        return OperationDtos.View.from(row);
    }
}
