package io.dlrwee.trackfit.security;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "persistent_logins")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "token")
public class PersistentLogin {

    @Id
    @Column(nullable = false, length = 64)
    @EqualsAndHashCode.Include
    private String series;

    @Column(nullable = false, length = 320)
    private String username;

    @Column(nullable = false, length = 64)
    private String token;

    @Column(nullable = false)
    private Instant lastUsed;
}
