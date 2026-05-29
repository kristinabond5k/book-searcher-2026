package com.example.bookplanner.service;

import com.example.bookplanner.dto.BookCreditRequestDto;
import com.example.bookplanner.dto.BookCreditResponseDto;
import com.example.bookplanner.exception.ResourceNotFoundException;
import com.example.bookplanner.model.entity.Book;
import com.example.bookplanner.model.entity.BookPerson;
import com.example.bookplanner.model.entity.Person;
import com.example.bookplanner.repository.BookPersonRepository;
import com.example.bookplanner.repository.BookRepository;
import com.example.bookplanner.repository.PersonRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookCreditService {

    private final BookPersonRepository bookPersonRepository;
    private final BookRepository bookRepository;
    private final PersonRepository personRepository;

    public BookCreditService(
            BookPersonRepository bookPersonRepository,
            BookRepository bookRepository,
            PersonRepository personRepository) {
        this.bookPersonRepository = bookPersonRepository;
        this.bookRepository = bookRepository;
        this.personRepository = personRepository;
    }

    @Transactional(readOnly = true)
    public List<BookCreditResponseDto> listByBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new ResourceNotFoundException("Book not found: " + bookId);
        }
        return bookPersonRepository.findByBook_Id(bookId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public BookCreditResponseDto add(Long bookId, BookCreditRequestDto dto) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));
        Person person = personRepository.findById(dto.personId())
                .orElseThrow(() -> new ResourceNotFoundException("Person not found: " + dto.personId()));
        BookPerson link = new BookPerson();
        link.setBook(book);
        link.setPerson(person);
        link.setCreditRole(dto.creditRole());
        try {
            return toResponse(bookPersonRepository.save(link));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This credit already exists for the book (same person and role)");
        }
    }

    @Transactional
    public void delete(Long bookId, Long creditId) {
        BookPerson link = bookPersonRepository.findById(creditId)
                .orElseThrow(() -> new ResourceNotFoundException("Book credit not found: " + creditId));
        if (!link.getBook().getId().equals(bookId)) {
            throw new ResourceNotFoundException("Book credit not found for book: " + bookId);
        }
        bookPersonRepository.delete(link);
    }

    private BookCreditResponseDto toResponse(BookPerson mp) {
        return new BookCreditResponseDto(
                mp.getId(),
                mp.getPerson().getId(),
                mp.getPerson().getName(),
                mp.getCreditRole()
        );
    }
}
