package com.example.bookplanner.service;

import com.example.bookplanner.exception.ResourceNotFoundException;
import com.example.bookplanner.model.WatchTaskStatus;
import com.example.bookplanner.model.entity.Book;
import com.example.bookplanner.model.entity.WatchTask;
import com.example.bookplanner.repository.BookRepository;
import com.example.bookplanner.repository.WatchTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class BookReadToggleService {

    private final WatchTaskRepository watchTaskRepository;
    private final BookRepository bookRepository;

    public BookReadToggleService(WatchTaskRepository watchTaskRepository, BookRepository bookRepository) {
        this.watchTaskRepository = watchTaskRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional
    public void toggleWatched(Long bookId) {
        bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
        List<WatchTask> watched = watchTaskRepository.findByBook_IdAndStatus(bookId, WatchTaskStatus.WATCHED);
        if (!watched.isEmpty()) {
            watchTaskRepository.deleteAll(watched);
        } else {
            Book book = bookRepository.findById(bookId).orElseThrow();
            WatchTask t = new WatchTask();
            t.setBook(book);
            t.setStatus(WatchTaskStatus.WATCHED);
            t.setCompletedDate(LocalDate.now());
            t.setPlannedDate(null);
            watchTaskRepository.save(t);
        }
    }

    @Transactional
    public void markWatchedFromPlanner(Long plannedTaskId) {
        WatchTask anchor = watchTaskRepository.findById(plannedTaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Watch task not found: " + plannedTaskId));
        if (anchor.getStatus() != WatchTaskStatus.PLANNED) {
            throw new IllegalStateException("Очікується запис зі статусом «Заплановано»");
        }
        Book book = anchor.getBook();
        List<WatchTask> planned = watchTaskRepository.findByBook_IdAndStatus(book.getId(), WatchTaskStatus.PLANNED);
        watchTaskRepository.deleteAll(planned);
        List<WatchTask> watched = watchTaskRepository.findByBook_IdAndStatus(book.getId(), WatchTaskStatus.WATCHED);
        watchTaskRepository.deleteAll(watched);
        WatchTask t = new WatchTask();
        t.setBook(book);
        t.setStatus(WatchTaskStatus.WATCHED);
        t.setCompletedDate(LocalDate.now());
        t.setPlannedDate(null);
        t.setReviewNote(anchor.getReviewNote());
        watchTaskRepository.save(t);
    }
}
