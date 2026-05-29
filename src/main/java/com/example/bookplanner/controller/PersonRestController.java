package com.example.bookplanner.controller;

import com.example.bookplanner.dto.PersonRequestDto;
import com.example.bookplanner.dto.PersonResponseDto;
import com.example.bookplanner.service.PersonService;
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
@RequestMapping("/api/persons")
public class PersonRestController {

    private final PersonService personService;

    public PersonRestController(PersonService personService) {
        this.personService = personService;
    }

    @GetMapping
    public List<PersonResponseDto> list() {
        return personService.findAll();
    }

    @GetMapping("/{id}")
    public PersonResponseDto get(@PathVariable("id") Long id) {
        return personService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonResponseDto create(@Valid @RequestBody PersonRequestDto dto) {
        return personService.create(dto);
    }

    @PutMapping("/{id}")
    public PersonResponseDto update(@PathVariable("id") Long id, @Valid @RequestBody PersonRequestDto dto) {
        return personService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        personService.delete(id);
    }
}
