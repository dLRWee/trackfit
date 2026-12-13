package io.dlrwee.trackfit.exercise.entity;

import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import io.dlrwee.trackfit.user.entity.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "exercises")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"targetMuscle", "owner"})
public class Exercise {

    public static final int TITLE_MAX_LENGTH = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(nullable = false, length = TITLE_MAX_LENGTH)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "target_muscle_id", nullable = false)
    private TargetMuscle targetMuscle;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updated;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant created;
}
