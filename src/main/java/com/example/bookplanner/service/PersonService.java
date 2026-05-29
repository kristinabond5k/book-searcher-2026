package com.example.bookplanner.service;

import com.example.bookplanner.dto.PersonRequestDto;
import com.example.bookplanner.dto.PersonResponseDto;
import com.example.bookplanner.exception.ResourceNotFoundException;
import com.example.bookplanner.model.entity.Person;
import com.example.bookplanner.repository.PersonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PersonService {

    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    @Transactional(readOnly = true)
    public List<PersonResponseDto> findAll() {
        return personRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public PersonResponseDto findById(Long id) {
        return toResponse(personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found: " + id)));
    }

    @Transactional
    public PersonResponseDto create(PersonRequestDto dto) {
        Person person = new Person();
        person.setName(dto.name());
        return toResponse(personRepository.save(person));
    }

    @Transactional
    public PersonResponseDto update(Long id, PersonRequestDto dto) {
        Person person = personRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Person not found: " + id));
        person.setName(dto.name());
        return toResponse(personRepository.save(person));
    }

    @Transactional
    public void delete(Long id) {
        if (!personRepository.existsById(id)) {
            throw new ResourceNotFoundException("Person not found: " + id);
        }
        personRepository.deleteById(id);
    }

    private PersonResponseDto toResponse(Person p) {
        return new PersonResponseDto(p.getId(), p.getName());
    }
}
