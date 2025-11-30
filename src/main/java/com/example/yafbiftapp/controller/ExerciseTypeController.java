package com.befit2.controller;

import com.befit2.model.ExerciseType;
import com.befit2.repository.ExerciseTypeRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/exercise-types")
public class ExerciseTypeController {

    private final ExerciseTypeRepository exerciseTypeRepository;

    public ExerciseTypeController(ExerciseTypeRepository exerciseTypeRepository) {
        this.exerciseTypeRepository = exerciseTypeRepository;
    }

    // PUBLIC list
    @GetMapping
    public String list(Model model) {
        model.addAttribute("types", exerciseTypeRepository.findAll());
        return "exercise-type/list";
    }

    // ADMIN SECTION BELOW

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/manage")
    public String manage(Model model) {
        model.addAttribute("types", exerciseTypeRepository.findAll());
        return "exercise-type/manage";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/manage/new")
    public String newTypeForm(Model model) {
        model.addAttribute("exerciseType", new ExerciseType());
        return "exercise-type/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/manage/save")
    public String saveType(@Valid @ModelAttribute("exerciseType") ExerciseType type,
                           BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "exercise-type/form";
        }
        exerciseTypeRepository.save(type);
        return "redirect:/exercise-types/manage";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/manage/edit/{id}")
    public String editType(@PathVariable Long id, Model model) {
        ExerciseType type = exerciseTypeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid ID: " + id));
        model.addAttribute("exerciseType", type);
        return "exercise-type/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/manage/delete/{id}")
    public String deleteType(@PathVariable Long id) {
        exerciseTypeRepository.deleteById(id);
        return "redirect:/exercise-types/manage";
    }
}
