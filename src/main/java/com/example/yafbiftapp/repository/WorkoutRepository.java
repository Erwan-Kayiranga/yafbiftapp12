package com.befit2.repository;

import com.befit2.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {

    List<Workout> findByTrainingSession_OwnerUsernameAndTrainingSession_StartTimeAfter(
            String ownerUsername,
            LocalDateTime after
    );
}
