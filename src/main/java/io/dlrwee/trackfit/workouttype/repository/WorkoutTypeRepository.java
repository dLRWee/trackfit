package io.dlrwee.trackfit.workouttype.repository;

import io.dlrwee.trackfit.workouttype.entity.WorkoutType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkoutTypeRepository extends JpaRepository<WorkoutType, UUID> {

    List<WorkoutType> findAllByOwnerId(UUID ownerId, Sort sort);

    Optional<WorkoutType> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
