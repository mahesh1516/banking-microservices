package banking.app;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class OutboxPublisher {
    static final String TOPIC="banking.ledger.v1";
    private final JdbcTemplate sql;
    private final KafkaTemplate<String,String> kafka;

    OutboxPublisher(JdbcTemplate sql,KafkaTemplate<String,String> kafka) {
        this.sql=sql;
        this.kafka=kafka;
    }

    @Scheduled(fixedDelayString="${BANK_OUTBOX_POLL_MS:1000}")
    @Transactional(rollbackFor=Exception.class)
    public void publishOne() throws Exception {
        var rows=sql.query("""
            select id,account_key,payload from outbox where published_at is null
            order by created_at,id limit 1 for update skip locked
            """,(rs,index)->new Event(rs.getObject(1,UUID.class),rs.getString(2),rs.getString(3)));
        if (rows.isEmpty()) return;
        var e=rows.get(0);
        kafka.send(TOPIC,e.key(),e.payload()).get(10,TimeUnit.SECONDS);
        sql.update("update outbox set published_at=now() where id=?",e.id());
    }

    record Event(UUID id,String key,String payload) {}
}

@Configuration
class LedgerTopic {
    @Bean
    NewTopic ledgerEventsTopic() { return new NewTopic(OutboxPublisher.TOPIC,3,(short)1); }
}
