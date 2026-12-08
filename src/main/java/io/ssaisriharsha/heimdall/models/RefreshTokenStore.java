package io.ssaisriharsha.heimdall.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;
import java.util.UUID;

@Entity
@Data
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class RefreshTokenStore {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID sid;

    @NotNull
    @Column(unique = true, nullable = false)
    private String token;

    @Column(nullable = false)
    @NotNull
    private int version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    private Status status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @NotNull
    private Audience audience;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Date createdAt;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_user_id")
    private SsoUser user;

    public enum Status {
        ROTATED,
        IN_USE
    }

    public enum Audience {
        FLASH,
        BROOK,
        TEST
    }
}
