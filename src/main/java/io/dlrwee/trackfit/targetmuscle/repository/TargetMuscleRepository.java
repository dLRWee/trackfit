package io.dlrwee.trackfit.targetmuscle.repository;

import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TargetMuscleRepository extends JpaRepository<TargetMuscle, UUID> {

    List<TargetMuscle> findAllByOwnerId(UUID ownerId, Sort sort);

    Optional<TargetMuscle> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
