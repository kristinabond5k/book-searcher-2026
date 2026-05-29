package com.example.bookplanner.controller;

import com.example.bookplanner.dto.BookCreditRequestDto;
import com.example.bookplanner.dto.BookCreditResponseDto;
import com.example.bookplanner.dto.BookImportRequestDto;
import com.example.bookplanner.dto.BookRequestDto;
import com.example.bookplanner.dto.BookResponseDto;
import com.example.bookplanner.service.BookCreditService;
import com.example.bookplanner.service.BookService;
import com.example.bookplanner.service.OpenLibraryBookImportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookRestController {

    private final BookService bookService;
    private final BookCreditService bookCreditService;
    private final OpenLibraryBookImportService openLibraryBookImportService;

    public BookRestController(
            BookService bookService,
            BookCreditService bookCreditService,
            OpenLibraryBookImportService openLibraryBookImportService) {
        this.bookService = bookService;
        this.bookCreditService = bookCreditService;
        this.openLibraryBookImportService = openLibraryBookImportService;
    }

    @GetMapping
    public List<BookResponseDto> list() {
        return bookService.findAll();
    }

    @GetMapping("/{id}")
    public BookResponseDto get(@PathVariable("id") Long id) {
        return bookService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponseDto create(@Valid @RequestBody BookRequestDto dto) {
        return bookService.create(dto);
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.OK)
    public BookResponseDto importFromOpenLibrary(@Valid @RequestBody BookImportRequestDto dto) {
        return openLibraryBookImportService.importByImdbId(dto.imdbId());
    }

    @PutMapping("/{id}")
    public BookResponseDto update(@PathVariable("id") Long id, @Valid @RequestBody BookRequestDto dto) {
        return bookService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        bookService.delete(id);
    }

    @GetMapping("/{bookId}/credits")
    public List<BookCreditResponseDto> listCredits(@PathVariable("bookId") Long bookId) {
        return bookCreditService.listByBook(bookId);
    }

    @PostMapping("/{bookId}/credits")
    @ResponseStatus(HttpStatus.CREATED)
    public BookCreditResponseDto addCredit(
            @PathVariable("bookId") Long bookId,
            @Valid @RequestBody BookCreditRequestDto dto) {
        return bookCreditService.add(bookId, dto);
    }

    @DeleteMapping("/{bookId}/credits/{creditId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCredit(@PathVariable("bookId") Long bookId, @PathVariable("creditId") Long creditId) {
        bookCreditService.delete(bookId, creditId);
    }
}
