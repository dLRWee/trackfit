package io.dlrwee.trackfit.targetmuscle.repository;

import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TargetMuscleRepository extends JpaRepository<TargetMuscle, UUID> { }
