package com.example.bookplanner.ui;

import com.example.bookplanner.dto.WatchTaskRequestDto;
import com.example.bookplanner.model.WatchTaskStatus;
import com.example.bookplanner.service.BookService;
import com.example.bookplanner.service.BookReadToggleService;
import com.example.bookplanner.service.PlannerViewService;
import com.example.bookplanner.service.WatchTaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class UiPlannerController {

    private final PlannerViewService plannerViewService;
    private final BookService bookService;
    private final WatchTaskService watchTaskService;
    private final BookReadToggleService bookReadToggleService;

    public UiPlannerController(
            PlannerViewService plannerViewService,
            BookService bookService,
            WatchTaskService watchTaskService,
            BookReadToggleService bookReadToggleService) {
        this.plannerViewService = plannerViewService;
        this.bookService = bookService;
        this.watchTaskService = watchTaskService;
        this.bookReadToggleService = bookReadToggleService;
    }

    @GetMapping("/ui/planner")
    public String planner(Model model) {
        model.addAttribute("days", plannerViewService.listPlannedByDate());
        model.addAttribute("books", bookService.findAll());
        model.addAttribute("defaultDate", LocalDate.now().plusDays(1));
        return "planner/planner";
    }

    @PostMapping("/ui/planner/add")
    public String addToPlan(
            @RequestParam("bookId") Long bookId,
            @RequestParam("plannedDate") LocalDate plannedDate,
            RedirectAttributes redirectAttributes) {
        watchTaskService.create(new WatchTaskRequestDto(
                bookId,
                plannedDate,
                WatchTaskStatus.PLANNED,
                null,
                null,
                null
        ));
        redirectAttributes.addFlashAttribute("message", "Додано в план на " + plannedDate);
        return "redirect:/ui/planner";
    }

    @PostMapping("/ui/planner/remove-task")
    public String removeFromPlan(@RequestParam("taskId") Long taskId, RedirectAttributes redirectAttributes) {
        watchTaskService.delete(taskId);
        redirectAttributes.addFlashAttribute("message", "Прибрано з плану");
        return "redirect:/ui/planner";
    }

    @PostMapping("/ui/planner/mark-watched")
    public String markWatchedFromPlan(@RequestParam("taskId") Long taskId, RedirectAttributes redirectAttributes) {
        bookReadToggleService.markWatchedFromPlanner(taskId);
        redirectAttributes.addFlashAttribute("message", "Позначено як прочитано; книгу прибрано з плану");
        return "redirect:/ui/planner";
    }

    @PostMapping("/ui/planner/update-review")
    public String updateReview(
            @RequestParam("taskId") Long taskId,
            @RequestParam(value = "reviewNote", required = false) String reviewNote,
            RedirectAttributes redirectAttributes) {
        watchTaskService.updateReview(taskId, reviewNote);
        redirectAttributes.addFlashAttribute("message", "Відгук збережено");
        return "redirect:/ui/planner";
    }

    @GetMapping("/ui/planner/tasks/{id}/watched")
    public String markWatchedLegacyGet(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute(
                "message",
                "Щоб позначити прочитане, натисни кнопку «Прочитано» на сторінці плану (це дія POST).");
        return "redirect:/ui/planner";
    }
}
