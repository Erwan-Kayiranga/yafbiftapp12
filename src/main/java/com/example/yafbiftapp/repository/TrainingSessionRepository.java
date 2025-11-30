package com.befit2.repository;

import com.befit2.model.TrainingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface TrainingSessionRepository extends JpaRepository<TrainingSession, Long> {

    List<TrainingSession> findByOwnerUsernameOrderByStartTimeDesc(String ownerUsername);

    List<TrainingSession> findByOwnerUsernameAndStartTimeBetweenOrderByStartTimeDesc(
            String ownerUsername,
            LocalDateTime start,
            LocalDateTime end
    );
}
