package io.dlrwee.trackfit.workout.entity;

import io.dlrwee.trackfit.user.entity.User;
import io.dlrwee.trackfit.workouttype.entity.WorkoutType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workouts")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"workoutType", "owner"})
public class Workout {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @Column(nullable = false)
    private Instant dateTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workout_type_id", nullable = false)
    private WorkoutType workoutType;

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
