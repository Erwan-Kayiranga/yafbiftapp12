package com.befit2.controller;

import com.befit2.model.TrainingSession;
import com.befit2.repository.TrainingSessionRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/sessions")
public class TrainingSessionController {

    private final TrainingSessionRepository trainingSessionRepository;

    public TrainingSessionController(TrainingSessionRepository trainingSessionRepository) {
        this.trainingSessionRepository = trainingSessionRepository;
    }

    // LIST with optional date filter (last x days etc.)
    @GetMapping
    public String listSessions(@RequestParam(required = false) String startDate,
                               @RequestParam(required = false) String endDate,
                               @AuthenticationPrincipal UserDetails user,
                               Model model) {

        String username = user.getUsername();
        List<TrainingSession> sessions;

        if (startDate != null && !startDate.isBlank()
                && endDate != null && !endDate.isBlank()) {

            LocalDateTime from = LocalDate.parse(startDate).atStartOfDay();
            LocalDateTime to = LocalDate.parse(endDate).atTime(LocalTime.MAX);

            sessions = trainingSessionRepository
                    .findByOwnerUsernameAndStartTimeBetweenOrderByStartTimeDesc(username, from, to);
        } else {
            sessions = trainingSessionRepository
                    .findByOwnerUsernameOrderByStartTimeDesc(username);
        }

        model.addAttribute("sessions", sessions);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "session/list";
    }

    @GetMapping("/new")
    public String newSessionForm(Model model) {
        TrainingSession session = new TrainingSession();
        session.setStartTime(LocalDateTime.now());
        session.setEndTime(LocalDateTime.now().plusHours(1));
        model.addAttribute("trainingSession", session);
        return "session/form";
    }

    @PostMapping("/save")
    public String saveSession(@Valid @ModelAttribute("trainingSession") TrainingSession form,
                              BindingResult result,
                              @AuthenticationPrincipal UserDetails user) {

        if (result.hasErrors()) {
            return "session/form";
        }

        // assign logged-in user automatically
        form.setOwnerUsername(user.getUsername());

        trainingSessionRepository.save(form);
        return "redirect:/sessions";
    }

    @GetMapping("/{id}/edit")
    public String editSession(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails user,
                              Model model) {

        TrainingSession session = trainingSessionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        // security check: only owner can edit
        if (!session.getOwnerUsername().equals(user.getUsername())) {
            throw new RuntimeException("You cannot edit this session");
        }

        model.addAttribute("trainingSession", session);
        return "session/form";
    }

    @PostMapping("/{id}/delete")
    public String deleteSession(@PathVariable Long id,
                                @AuthenticationPrincipal UserDetails user) {

        TrainingSession session = trainingSessionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.getOwnerUsername().equals(user.getUsername())) {
            throw new RuntimeException("You cannot delete this session");
        }

        trainingSessionRepository.delete(session);
        return "redirect:/sessions";
    }
}
