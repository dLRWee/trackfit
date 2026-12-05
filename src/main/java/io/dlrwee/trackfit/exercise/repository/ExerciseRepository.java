package io.dlrwee.trackfit.exercise.repository;

import io.dlrwee.trackfit.exercise.entity.Exercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ExerciseRepository extends JpaRepository<Exercise, UUID> {

    boolean existsByTargetMuscleId(UUID id);
}
