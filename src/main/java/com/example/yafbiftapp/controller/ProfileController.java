package com.befit2.controller;

import com.befit2.repository.TrainingSessionRepository;
import com.befit2.repository.WorkoutRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    private final TrainingSessionRepository trainingSessionRepository;
    private final WorkoutRepository workoutRepository;

    public ProfileController(TrainingSessionRepository trainingSessionRepository,
                             WorkoutRepository workoutRepository) {
        this.trainingSessionRepository = trainingSessionRepository;
        this.workoutRepository = workoutRepository;
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails user, Model model) {

        String username = user.getUsername();

        long sessionCount = trainingSessionRepository
                .findByOwnerUsernameOrderByStartTimeDesc(username)
                .size();

        long workoutCount = workoutRepository
                .findByTrainingSession_OwnerUsernameAndTrainingSession_StartTimeAfter(
                        username,
                        java.time.LocalDateTime.MIN
                ).size();

        model.addAttribute("username", username);
        model.addAttribute("sessionCount", sessionCount);
        model.addAttribute("workoutCount", workoutCount);

        return "profile/index";
    }
}
