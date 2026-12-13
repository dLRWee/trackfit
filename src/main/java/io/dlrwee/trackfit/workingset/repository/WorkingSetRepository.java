package io.dlrwee.trackfit.workingset.repository;

import io.dlrwee.trackfit.workingset.entity.WorkingSet;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkingSetRepository extends JpaRepository<WorkingSet, UUID> {

    List<WorkingSet> findAllByOwnerId(UUID ownerId, Sort sort);

    Optional<WorkingSet> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByExerciseIdAndOwnerId(UUID exerciseId, UUID ownerId);

    void deleteAllByWorkoutIdAndOwnerId(UUID workoutId, UUID ownerId);
}
