package banking.app;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ProjectionService {
    private final JdbcTemplate sql;
    private final ObjectMapper json;
    private final LedgerEntryRepository entries;
    ProjectionService(JdbcTemplate sql,ObjectMapper json,LedgerEntryRepository entries) {
        this.sql=sql;
        this.json=json;
        this.entries=entries;
    }

    @KafkaListener(topics="banking.ledger.v1")
    @Transactional
    public void consume(String payload) throws JsonProcessingException {
        var event=json.readValue(payload,ProjectionDtos.Event.class);
        sql.update("""
            insert into notification_entries(event_id,posting_id,account_id,owner,delta,currency,kind,posted_at)
            values (?,?,?,?,?,?,?,?) on conflict(event_id) do nothing
            """,event.eventId(),event.postingId(),event.accountId(),event.owner(),event.delta(),
            event.currency(),event.kind(),Timestamp.from(event.postedAt()));
    }

    List<ProjectionDtos.Entry> list(UUID owner,UUID account) {
        var records=account==null ? entries.findTop100ByOwnerOrderByPostedAtDesc(owner)
            : entries.findTop100ByOwnerAndAccountIdOrderByPostedAtDesc(owner,account);
        return records.stream().map(ProjectionDtos.Entry::from).toList();
    }
}
