package com.example.bookplanner.ui;

import com.example.bookplanner.service.WatchHistoryViewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UiHistoryController {

    private final WatchHistoryViewService watchHistoryViewService;

    public UiHistoryController(WatchHistoryViewService watchHistoryViewService) {
        this.watchHistoryViewService = watchHistoryViewService;
    }

    @GetMapping("/ui/history")
    public String history(Model model) {
        model.addAttribute("days", watchHistoryViewService.listHistoryByCompletedDate());
        return "history/history";
    }
}
