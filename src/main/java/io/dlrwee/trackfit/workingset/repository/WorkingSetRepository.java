package io.dlrwee.trackfit.workingset.repository;

import io.dlrwee.trackfit.workingset.entity.WorkingSet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkingSetRepository extends JpaRepository<WorkingSet, UUID> {

    boolean existsByExerciseId(UUID id);
    void deleteAllByWorkoutId(UUID id);
}
