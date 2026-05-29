package com.example.bookplanner.service;

import com.example.bookplanner.dto.BookRequestDto;
import com.example.bookplanner.dto.BookResponseDto;
import com.example.bookplanner.exception.ResourceNotFoundException;
import com.example.bookplanner.model.entity.Book;
import com.example.bookplanner.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<BookResponseDto> findAll() {
        return bookRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponseDto findById(Long id) {
        return toResponse(bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id)));
    }

    @Transactional
    public BookResponseDto create(BookRequestDto dto) {
        Book book = new Book();
        apply(dto, book);
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public BookResponseDto update(Long id, BookRequestDto dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        apply(dto, book);
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found: " + id);
        }
        bookRepository.deleteById(id);
    }

    private void apply(BookRequestDto dto, Book book) {
        if (dto.totalPages() != null && dto.totalPages() <= 0) {
            throw new IllegalStateException("Кількість сторінок у книзі має бути більше 0");
        }
        book.setTitle(dto.title());
        book.setReleaseYear(dto.releaseYear());
        book.setImdbId(dto.imdbId());
        book.setPlotSummary(dto.plotSummary());
        book.setPosterUrl(dto.posterUrl());
        book.setTotalPages(dto.totalPages());
    }

    private BookResponseDto toResponse(Book book) {
        return new BookResponseDto(
                book.getId(),
                book.getTitle(),
                book.getReleaseYear(),
                book.getImdbId(),
                book.getPlotSummary(),
                book.getPosterUrl(),
                book.getTotalPages()
        );
    }
}
