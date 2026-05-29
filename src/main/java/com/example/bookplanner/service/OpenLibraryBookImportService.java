package com.example.bookplanner.service;

import com.example.bookplanner.dto.BookRequestDto;
import com.example.bookplanner.dto.BookResponseDto;
import com.example.bookplanner.model.entity.Book;
import com.example.bookplanner.openlibrary.OpenLibraryClient;
import com.example.bookplanner.openlibrary.OpenLibraryWorkJson;
import com.example.bookplanner.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OpenLibraryBookImportService {

    private static final Pattern YEAR = Pattern.compile("(\\d{4})");

    private final OpenLibraryClient openLibraryClient;
    private final BookRepository bookRepository;
    private final BookService bookService;

    public OpenLibraryBookImportService(
            OpenLibraryClient openLibraryClient,
            BookRepository bookRepository,
            BookService bookService) {
        this.openLibraryClient = openLibraryClient;
        this.bookRepository = bookRepository;
        this.bookService = bookService;
    }

    @Transactional
    public BookResponseDto importByImdbId(String rawImdbId) {
        OpenLibraryWorkJson json = openLibraryClient.fetchByImdbId(rawImdbId);
        BookRequestDto dto = map(json);
        return bookRepository.findByImdbId(dto.imdbId())
                .map(Book::getId)
                .map(id -> bookService.update(id, dto))
                .orElseGet(() -> bookService.create(dto));
    }

    private static BookRequestDto map(OpenLibraryWorkJson json) {
        String imdbId = json.imdbId();
        if (imdbId == null || imdbId.isBlank()) {
            imdbId = "";
        }
        imdbId = OpenLibraryClient.normalizeImdbId(imdbId);
        String title = json.title() != null && !json.title().isBlank() ? json.title() : "Без назви";
        String poster = null;
        if (json.covers() != null && !json.covers().isEmpty() && json.covers().get(0) != null) {
            poster = "https://covers.openlibrary.org/b/id/" + json.covers().get(0) + "-L.jpg";
        }
        String plot = OpenLibraryClient.descriptionText(json.plot());
        return new BookRequestDto(title, firstYear(json.year()), imdbId, plot, poster, null);
    }

    private static Integer firstYear(String yearField) {
        if (yearField == null) {
            return null;
        }
        Matcher m = YEAR.matcher(yearField);
        return m.find() ? Integer.parseInt(m.group(1)) : null;
    }
}
