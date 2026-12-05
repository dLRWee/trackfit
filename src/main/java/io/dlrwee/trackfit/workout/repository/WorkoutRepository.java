package io.dlrwee.trackfit.workout.repository;

import io.dlrwee.trackfit.workout.entity.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkoutRepository extends JpaRepository<Workout, UUID> {

    boolean existsByWorkoutTypeId(UUID id);
}
