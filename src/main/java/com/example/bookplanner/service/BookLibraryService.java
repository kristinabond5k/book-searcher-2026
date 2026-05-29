package com.example.bookplanner.service;

import com.example.bookplanner.dto.BookCardViewDto;
import com.example.bookplanner.dto.BookLibrarySectionsDto;
import com.example.bookplanner.dto.BookResponseDto;
import com.example.bookplanner.model.BookLibraryStatus;
import com.example.bookplanner.model.WatchTaskStatus;
import com.example.bookplanner.model.entity.WatchTask;
import com.example.bookplanner.repository.WatchTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookLibraryService {

    private final BookService bookService;
    private final WatchTaskRepository watchTaskRepository;

    public BookLibraryService(BookService bookService, WatchTaskRepository watchTaskRepository) {
        this.bookService = bookService;
        this.watchTaskRepository = watchTaskRepository;
    }

    @Transactional(readOnly = true)
    public BookLibrarySectionsDto listSections() {
        List<BookResponseDto> books = bookService.findAll();
        List<WatchTask> tasks = watchTaskRepository.findAll();
        Map<Long, List<WatchTask>> tasksByBookId = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getBook().getId()));

        List<BookCardViewDto> cards = books.stream()
                .map(b -> toCard(b, tasksByBookId.getOrDefault(b.id(), List.of())))
                .toList();

        Comparator<BookCardViewDto> byTitle =
                Comparator.comparing(BookCardViewDto::title, String.CASE_INSENSITIVE_ORDER);

        List<BookCardViewDto> planned = cards.stream()
                .filter(c -> c.status() == BookLibraryStatus.PLANNED)
                .sorted(byTitle)
                .toList();
        List<BookCardViewDto> watched = cards.stream()
                .filter(c -> c.status() == BookLibraryStatus.WATCHED)
                .sorted(byTitle)
                .toList();
        List<BookCardViewDto> inLibrary = cards.stream()
                .filter(c -> c.status() == BookLibraryStatus.IN_LIBRARY)
                .sorted(byTitle)
                .toList();

        return new BookLibrarySectionsDto(planned, watched, inLibrary);
    }

    @Transactional(readOnly = true)
    public List<BookCardViewDto> listAllCardsFlat() {
        List<BookResponseDto> books = bookService.findAll();
        List<WatchTask> tasks = watchTaskRepository.findAll();
        Map<Long, List<WatchTask>> tasksByBookId = tasks.stream()
                .collect(Collectors.groupingBy(t -> t.getBook().getId()));

        return books.stream()
                .map(b -> toCard(b, tasksByBookId.getOrDefault(b.id(), List.of())))
                .sorted(Comparator.comparing(BookCardViewDto::title, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private static BookCardViewDto toCard(BookResponseDto book, List<WatchTask> bookTasks) {
        BookLibraryStatus status = resolveStatus(bookTasks);
        return new BookCardViewDto(
                book.id(),
                book.title(),
                book.releaseYear(),
                book.posterUrl(),
                book.plotSummary(),
                book.totalPages(),
                status
        );
    }

    static BookLibraryStatus resolveStatus(List<WatchTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return BookLibraryStatus.IN_LIBRARY;
        }
        boolean hasWatched = tasks.stream().anyMatch(t -> t.getStatus() == WatchTaskStatus.WATCHED);
        boolean hasPlanned = tasks.stream().anyMatch(t -> t.getStatus() == WatchTaskStatus.PLANNED);
        if (hasWatched) {
            return BookLibraryStatus.WATCHED;
        }
        if (hasPlanned) {
            return BookLibraryStatus.PLANNED;
        }
        return BookLibraryStatus.IN_LIBRARY;
    }
}
