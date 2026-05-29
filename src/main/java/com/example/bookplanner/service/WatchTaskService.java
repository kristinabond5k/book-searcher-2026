package com.example.bookplanner.service;

import com.example.bookplanner.dto.WatchTaskRequestDto;
import com.example.bookplanner.dto.WatchTaskResponseDto;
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
public class WatchTaskService {

    private final WatchTaskRepository watchTaskRepository;
    private final BookRepository bookRepository;

    public WatchTaskService(WatchTaskRepository watchTaskRepository, BookRepository bookRepository) {
        this.watchTaskRepository = watchTaskRepository;
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<WatchTaskResponseDto> findAll() {
        return watchTaskRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public WatchTaskResponseDto findById(Long id) {
        return toResponse(watchTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Watch task not found: " + id)));
    }

    @Transactional(readOnly = true)
    public List<WatchTaskResponseDto> findByBookId(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new ResourceNotFoundException("Book not found: " + bookId);
        }
        return watchTaskRepository.findByBook_Id(bookId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public WatchTaskResponseDto create(WatchTaskRequestDto dto) {
        Book book = bookRepository.findById(dto.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + dto.bookId()));
        WatchTask task = new WatchTask();
        task.setBook(book);
        apply(dto, task);
        if (task.getStatus() == null) {
            task.setStatus(WatchTaskStatus.PLANNED);
        }
        return toResponse(watchTaskRepository.save(task));
    }

    @Transactional
    public WatchTaskResponseDto update(Long id, WatchTaskRequestDto dto) {
        WatchTask task = watchTaskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Watch task not found: " + id));
        Book book = bookRepository.findById(dto.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + dto.bookId()));
        task.setBook(book);
        apply(dto, task);
        if (task.getStatus() == null) {
            task.setStatus(WatchTaskStatus.PLANNED);
        }
        return toResponse(watchTaskRepository.save(task));
    }

    @Transactional
    public void delete(Long id) {
        if (!watchTaskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Watch task not found: " + id);
        }
        watchTaskRepository.deleteById(id);
    }

    @Transactional
    public void updateReview(Long taskId, String reviewNote) {
        WatchTask task = watchTaskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Watch task not found: " + taskId));
        task.setReviewNote(reviewNote);
        watchTaskRepository.save(task);
    }

    private void apply(WatchTaskRequestDto dto, WatchTask task) {
        task.setPlannedDate(dto.plannedDate());
        WatchTaskStatus s = dto.status() != null ? dto.status() : WatchTaskStatus.PLANNED;
        task.setStatus(s);
        task.setCompanionNote(dto.companionNote());
        task.setReviewNote(dto.reviewNote());
        if (s == WatchTaskStatus.WATCHED) {
            task.setCompletedDate(dto.completedDate() != null ? dto.completedDate() : LocalDate.now());
        } else {
            task.setCompletedDate(null);
        }
    }

    private WatchTaskResponseDto toResponse(WatchTask t) {
        return new WatchTaskResponseDto(
                t.getId(),
                t.getBook().getId(),
                t.getBook().getTitle(),
                t.getPlannedDate(),
                t.getCompletedDate(),
                t.getStatus(),
                t.getCompanionNote(),
                t.getReviewNote()
        );
    }
}
