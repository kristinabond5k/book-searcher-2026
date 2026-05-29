package com.example.bookplanner.ui;

import com.example.bookplanner.dto.BookResponseDto;
import com.example.bookplanner.service.BookLibraryService;
import com.example.bookplanner.service.BookService;
import com.example.bookplanner.service.BookReadToggleService;
import com.example.bookplanner.service.OpenLibraryBookImportService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ui/books")
public class UiBookController {

    private final BookService bookService;
    private final BookLibraryService bookLibraryService;
    private final BookReadToggleService bookReadToggleService;
    private final OpenLibraryBookImportService openLibraryBookImportService;

    public UiBookController(
            BookService bookService,
            BookLibraryService bookLibraryService,
            BookReadToggleService bookReadToggleService,
            OpenLibraryBookImportService openLibraryBookImportService) {
        this.bookService = bookService;
        this.bookLibraryService = bookLibraryService;
        this.bookReadToggleService = bookReadToggleService;
        this.openLibraryBookImportService = openLibraryBookImportService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("cards", bookLibraryService.listAllCardsFlat());
        model.addAttribute("hasBooks", !bookService.findAll().isEmpty());
        return "books/list";
    }

    @PostMapping("/{id}/toggle-watched")
    public String toggleWatched(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        bookReadToggleService.toggleWatched(id);
        redirectAttributes.addFlashAttribute("message", "Статус читання оновлено");
        return "redirect:/ui/books";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") Long id, Model model) {
        model.addAttribute("bookForm", BookForm.from(bookService.findById(id)));
        model.addAttribute("bookId", id);
        return "books/form";
    }

    @PostMapping("/{id}/update")
    public String update(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("bookForm") BookForm bookForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("bookId", id);
            return "books/form";
        }
        bookService.update(id, bookForm.toRequest());
        redirectAttributes.addFlashAttribute("message", "Збережено");
        return "redirect:/ui/books";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        bookService.delete(id);
        redirectAttributes.addFlashAttribute("message", "Видалено");
        return "redirect:/ui/books";
    }

    @GetMapping("/import")
    public String importForm() {
        return "books/import";
    }

    @PostMapping("/import")
    public String importFromOpenLibrary(
            @RequestParam("imdbId") String imdbId, RedirectAttributes redirectAttributes) {
        if (imdbId == null || imdbId.isBlank()) {
            throw new IllegalStateException("Вкажіть ID книги");
        }
        BookResponseDto saved = openLibraryBookImportService.importByImdbId(imdbId);
        redirectAttributes.addFlashAttribute("message", "Імпорт з OpenLibrary: " + saved.title());
        return "redirect:/ui/books/" + saved.id() + "/edit";
    }
}
