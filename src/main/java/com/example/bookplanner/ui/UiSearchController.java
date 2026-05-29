package com.example.bookplanner.ui;

import com.example.bookplanner.dto.BookResponseDto;
import com.example.bookplanner.dto.OpenLibrarySearchResultDto;
import com.example.bookplanner.openlibrary.OpenLibraryClient;
import com.example.bookplanner.service.OpenLibraryBookImportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class UiSearchController {

    private final OpenLibraryClient openLibraryClient;
    private final OpenLibraryBookImportService openLibraryBookImportService;

    public UiSearchController(
            OpenLibraryClient openLibraryClient,
            OpenLibraryBookImportService openLibraryBookImportService) {
        this.openLibraryClient = openLibraryClient;
        this.openLibraryBookImportService = openLibraryBookImportService;
    }

    @GetMapping("/ui/search")
    public String search(@RequestParam(value = "q", required = false) String q, Model model) {
        model.addAttribute("query", q != null ? q.trim() : "");
        if (q == null || q.isBlank()) {
            model.addAttribute("results", List.<OpenLibrarySearchResultDto>of());
            model.addAttribute("searchError", null);
            return "search/results";
        }
        try {
            List<OpenLibrarySearchResultDto> results = openLibraryClient.searchBooksByTitle(q.trim());
            model.addAttribute("results", results);
            model.addAttribute("searchError", null);
        } catch (IllegalStateException e) {
            model.addAttribute("searchError", e.getMessage());
            model.addAttribute("results", List.<OpenLibrarySearchResultDto>of());
        } catch (Exception e) {
            model.addAttribute("searchError", "Помилка запиту до OpenLibrary: " + e.getMessage());
            model.addAttribute("results", List.<OpenLibrarySearchResultDto>of());
        }
        return "search/results";
    }

    @PostMapping("/ui/search/add")
    public String addToLibrary(@RequestParam("imdbId") String imdbId, RedirectAttributes redirectAttributes) {
        if (imdbId == null || imdbId.isBlank()) {
            redirectAttributes.addFlashAttribute("message", "Немає ідентифікатора книги");
            return "redirect:/ui/search";
        }
        try {
            BookResponseDto saved = openLibraryBookImportService.importByImdbId(imdbId);
            redirectAttributes.addFlashAttribute("message", "Додано в бібліотеку: " + saved.title());
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("message", e.getMessage());
        }
        return "redirect:/ui/books";
    }
}
