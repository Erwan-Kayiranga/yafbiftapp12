package com.befit2.controller;

import com.befit2.model.Workout;
import com.befit2.repository.WorkoutRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class StatisticsController {

    private final WorkoutRepository workoutRepository;

    public StatisticsController(WorkoutRepository workoutRepository) {
        this.workoutRepository = workoutRepository;
    }

    @GetMapping("/stats")
    public String stats(@AuthenticationPrincipal UserDetails user, Model model) {

        String username = user.getUsername();
        LocalDateTime fourWeeksAgo = LocalDateTime.now().minusWeeks(4);

        List<Workout> recentWorkouts =
                workoutRepository.findByTrainingSession_OwnerUsernameAndTrainingSession_StartTimeAfter(
                        username, fourWeeksAgo
                );

        // group by exercise type
        Map<String, List<Workout>> grouped = recentWorkouts.stream()
                .collect(Collectors.groupingBy(w -> w.getExerciseType().getName()));

        // create a DTO list for the view
        List<ExerciseStatsRow> rows = new ArrayList<>();

        for (Map.Entry<String, List<Workout>> entry : grouped.entrySet()) {
            String exerciseName = entry.getKey();
            List<Workout> wList = entry.getValue();

            long performedCount = wList.size();

            long totalReps = wList.stream()
                    .mapToLong(w -> (long) w.getSets() * w.getReps())
                    .sum();

            double maxWeight = wList.stream()
                    .mapToDouble(Workout::getWeight)
                    .max()
                    .orElse(0.0);

            double avgWeight = wList.stream()
                    .mapToDouble(Workout::getWeight)
                    .average()
                    .orElse(0.0);

            ExerciseStatsRow row = new ExerciseStatsRow(
                    exerciseName,
                    performedCount,
                    totalReps,
                    avgWeight,
                    maxWeight
            );

            rows.add(row);
        }

        model.addAttribute("rows", rows);
        return "stats/index";
    }

    public static class ExerciseStatsRow {
        private final String exerciseName;
        private final long timesPerformed;
        private final long totalReps;
        private final double avgWeight;
        private final double maxWeight;

        public ExerciseStatsRow(String exerciseName,
                                long timesPerformed,
                                long totalReps,
                                double avgWeight,
                                double maxWeight) {
            this.exerciseName = exerciseName;
            this.timesPerformed = timesPerformed;
            this.totalReps = totalReps;
            this.avgWeight = avgWeight;
            this.maxWeight = maxWeight;
        }

        public String getExerciseName() {
            return exerciseName;
        }

        public long getTimesPerformed() {
            return timesPerformed;
        }

        public long getTotalReps() {
            return totalReps;
        }

        public double getAvgWeight() {
            return avgWeight;
        }

        public double getMaxWeight() {
            return maxWeight;
        }
    }
}
