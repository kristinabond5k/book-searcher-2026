package com.example.bookplanner.repository;

import com.example.bookplanner.model.entity.BookPerson;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookPersonRepository extends JpaRepository<BookPerson, Long> {

    List<BookPerson> findByBook_Id(Long bookId);

    List<BookPerson> findByPersonId(Long personId);
}
