package banking.app;

import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name="identities")
class Identity {
    @Id UUID id;
    @Column(nullable=false,unique=true) String username;
    @Column(nullable=false) String passwordHash;
    @Column(nullable=false) String role;
    protected Identity() {}
    Identity(String username, String passwordHash, String role) {
        this.id=UUID.randomUUID();
        this.username=username;
        this.passwordHash=passwordHash;
        this.role=role;
    }
}
