package com.example.bookplanner.repository;

import com.example.bookplanner.model.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByImdbId(String imdbId);
}
