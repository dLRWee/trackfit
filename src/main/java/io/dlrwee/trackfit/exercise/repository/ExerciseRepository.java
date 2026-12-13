package io.dlrwee.trackfit.exercise.repository;

import io.dlrwee.trackfit.exercise.entity.Exercise;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ExerciseRepository extends JpaRepository<Exercise, UUID> {

    List<Exercise> findAllByOwnerId(UUID ownerId, Sort sort);

    Optional<Exercise> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByTargetMuscleIdAndOwnerId(UUID targetMuscleId, UUID ownerId);
}
