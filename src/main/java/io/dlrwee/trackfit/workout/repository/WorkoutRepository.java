package io.dlrwee.trackfit.workout.repository;

import io.dlrwee.trackfit.workout.entity.Workout;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkoutRepository extends JpaRepository<Workout, UUID> {

    List<Workout> findAllByOwnerId(UUID ownerId, Sort sort);

    Optional<Workout> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByWorkoutTypeIdAndOwnerId(UUID workoutTypeId, UUID ownerId);
}
