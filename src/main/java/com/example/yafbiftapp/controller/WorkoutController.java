package com.befit2.controller;

import com.befit2.model.ExerciseType;
import com.befit2.model.TrainingSession;
import com.befit2.model.Workout;
import com.befit2.repository.ExerciseTypeRepository;
import com.befit2.repository.TrainingSessionRepository;
import com.befit2.repository.WorkoutRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/workouts")
public class WorkoutController {

    private final WorkoutRepository workoutRepository;
    private final TrainingSessionRepository trainingSessionRepository;
    private final ExerciseTypeRepository exerciseTypeRepository;

    public WorkoutController(WorkoutRepository workoutRepository,
                             TrainingSessionRepository trainingSessionRepository,
                             ExerciseTypeRepository exerciseTypeRepository) {
        this.workoutRepository = workoutRepository;
        this.trainingSessionRepository = trainingSessionRepository;
        this.exerciseTypeRepository = exerciseTypeRepository;
    }

    @GetMapping("/add/{sessionId}")
    public String newWorkoutForm(@PathVariable Long sessionId,
                                 @AuthenticationPrincipal UserDetails user,
                                 Model model) {

        TrainingSession session = trainingSessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getOwnerUsername().equals(user.getUsername())) {
            throw new RuntimeException("You cannot add workout to this session");
        }

        Workout workout = new Workout();
        workout.setTrainingSession(session);

        List<ExerciseType> allTypes = exerciseTypeRepository.findAll();

        model.addAttribute("workout", workout);
        model.addAttribute("exerciseTypes", allTypes);

        return "workout/form";
    }

    @PostMapping("/save")
    public String saveWorkout(@Valid @ModelAttribute("workout") Workout workout,
                              BindingResult result,
                              @RequestParam Long exerciseTypeId,
                              @AuthenticationPrincipal UserDetails user) {

        if (result.hasErrors()) {
            // we need the types again for the form
            List<ExerciseType> allTypes = exerciseTypeRepository.findAll();
            result.getModel().put("exerciseTypes", allTypes);
            return "workout/form";
        }

        // ensure session exists & belongs to user
        TrainingSession session = trainingSessionRepository.findById(workout.getTrainingSession().getId())
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getOwnerUsername().equals(user.getUsername())) {
            throw new RuntimeException("You cannot modify this session");
        }

        ExerciseType type = exerciseTypeRepository.findById(exerciseTypeId)
                .orElseThrow(() -> new IllegalArgumentException("Exercise type not found"));

        workout.setExerciseType(type);
        workout.setTrainingSession(session);

        workoutRepository.save(workout);

        return "redirect:/sessions";
    }

    @PostMapping("/{id}/delete")
    public String deleteWorkout(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails user) {

        Workout workout = workoutRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workout not found"));

        TrainingSession session = workout.getTrainingSession();

        if (!session.getOwnerUsername().equals(user.getUsername())) {
            throw new RuntimeException("You cannot delete this workout");
        }

        workoutRepository.delete(workout);
        return "redirect:/sessions";
    }
}
