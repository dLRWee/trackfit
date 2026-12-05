package io.dlrwee.trackfit.workouttype.repository;

import io.dlrwee.trackfit.workouttype.entity.WorkoutType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkoutTypeRepository extends JpaRepository<WorkoutType, UUID> { }
