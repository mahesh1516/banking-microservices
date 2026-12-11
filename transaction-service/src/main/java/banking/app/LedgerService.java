package banking.app;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class LedgerService {
    private final PostingRepository postings;
    private final AccountClient accounts;
    private final JdbcTemplate sql;
    private final ObjectMapper json;
    private final String internalToken;

    LedgerService(PostingRepository postings, AccountClient accounts, JdbcTemplate sql, ObjectMapper json,
                  @Value("${bank.security.internal-token}") String internalToken) {
        this.postings=postings;
        this.accounts=accounts;
        this.sql=sql;
        this.json=json;
        this.internalToken=internalToken;
    }

    LedgerDtos.Balance balance(Jwt jwt, UUID accountId) {
        var info=account(jwt,accountId);
        Access.owner(jwt,info.owner());
        var balances=sql.query("select balance from ledger_accounts where id = ?",
            (rs,index) -> rs.getBigDecimal(1), accountId);
        return new LedgerDtos.Balance(accountId,info.currency(),
            balances.isEmpty() ? BigDecimal.ZERO.setScale(2) : balances.get(0));
    }

    @Transactional
    LedgerDtos.Receipt move(Jwt jwt, String kind, String key, UUID source, UUID dest, BigDecimal amount) {
        validateAmount(amount);
        if (key == null || !key.matches("[A-Za-z0-9._-]{1,96}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Idempotency-Key");
        }
        if (source == null && dest == null || source != null && source.equals(dest)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid source and destination");
        }
        var actor=Access.subject(jwt);
        var debit=source == null ? null : account(jwt,source);
        var credit=dest == null ? null : account(jwt,dest);
        if (debit != null) Access.owner(jwt,debit.owner());
        if (debit != null && credit != null && !debit.currency().equals(credit.currency())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Currencies differ");
        }
        String currency=debit == null ? credit.currency() : debit.currency();

        // Serialize the same actor/key even when two requests affect different accounts.
        sql.query("select pg_advisory_xact_lock(hashtextextended(?, 0))", rs -> {}, actor + ":" + key);
        var existing=postings.findByActorAndRequestKey(actor,key);
        if (existing.isPresent()) {
            var p=existing.get();
            if (!Objects.equals(p.source,source) || !Objects.equals(p.destination,dest)
                    || !p.kind.equals(kind) || p.amount.compareTo(amount)!=0) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Idempotency key payload differs");
            }
            return LedgerDtos.Receipt.from(p);
        }

        UUID debitId=debit == null ? clearing(currency) : source;
        UUID creditId=credit == null ? clearing(currency) : dest;
        // Upserts and row locks both follow one global order.
        for (var id : java.util.stream.Stream.of(debitId,creditId).sorted().toList()) {
            sql.update("insert into ledger_accounts(id,currency,balance) values (?, ?, 0) on conflict (id) do nothing", id,currency);
            sql.queryForObject("select balance from ledger_accounts where id = ? for update", BigDecimal.class,id);
        }
        if (debit != null && sql.queryForObject("select balance from ledger_accounts where id = ?",
                BigDecimal.class,debitId).compareTo(amount)<0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient available funds");
        }
        sql.update("update ledger_accounts set balance = balance - ? where id = ?",amount,debitId);
        sql.update("update ledger_accounts set balance = balance + ? where id = ?",amount,creditId);

        var posting=postings.saveAndFlush(new Posting(actor,key,source,dest,
            debit==null?null:debit.owner(),credit==null?null:credit.owner(),amount,currency,kind));
        line(posting,debitId,amount.negate());
        line(posting,creditId,amount);
        if (debit!=null) event(posting,debit,amount.negate());
        if (credit!=null) event(posting,credit,amount);
        return LedgerDtos.Receipt.from(posting);
    }

    Posting get(Jwt jwt, UUID id) {
        var p=postings.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Posting not found"));
        var actor=Access.subject(jwt);
        if (!Access.admin(jwt) && !actor.equals(p.sourceOwner) && !actor.equals(p.destinationOwner)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Posting access denied");
        }
        return p;
    }

    static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2 || amount.precision()-amount.scale() > 14) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid amount");
        }
    }

    private AccountClient.AccountInfo account(Jwt jwt, UUID id) {
        return accounts.lookup(id,"Bearer "+jwt.getTokenValue(),internalToken);
    }

    private static UUID clearing(String currency) {
        return UUID.nameUUIDFromBytes(("bank-clearing:"+currency).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private void line(Posting posting, UUID ledgerAccount, BigDecimal amount) {
        sql.update("insert into journal_lines(posting_id, ledger_account_id, signed_amount) values (?,?,?)",
            posting.id,ledgerAccount,amount);
    }

    private void event(Posting p, AccountClient.AccountInfo a, BigDecimal delta) {
        var event=new LedgerDtos.Event(UUID.randomUUID(),p.id,a.id(),a.owner(),delta,p.currency,p.kind,p.postedAt);
        try {
            sql.update("insert into outbox(id, account_key, payload) values (?,?,?)",
                event.eventId(),a.id().toString(),json.writeValueAsString(event));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot encode ledger event",ex);
        }
    }
}
