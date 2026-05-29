package com.example.bookplanner.controller;

import com.example.bookplanner.dto.WatchTaskRequestDto;
import com.example.bookplanner.dto.WatchTaskResponseDto;
import com.example.bookplanner.service.WatchTaskService;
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
@RequestMapping("/api/watch-tasks")
public class WatchTaskRestController {

    private final WatchTaskService watchTaskService;

    public WatchTaskRestController(WatchTaskService watchTaskService) {
        this.watchTaskService = watchTaskService;
    }

    @GetMapping
    public List<WatchTaskResponseDto> list() {
        return watchTaskService.findAll();
    }

    @GetMapping("/book/{bookId}")
    public List<WatchTaskResponseDto> listByBook(@PathVariable("bookId") Long bookId) {
        return watchTaskService.findByBookId(bookId);
    }

    @GetMapping("/{id}")
    public WatchTaskResponseDto get(@PathVariable("id") Long id) {
        return watchTaskService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WatchTaskResponseDto create(@Valid @RequestBody WatchTaskRequestDto dto) {
        return watchTaskService.create(dto);
    }

    @PutMapping("/{id}")
    public WatchTaskResponseDto update(@PathVariable("id") Long id, @Valid @RequestBody WatchTaskRequestDto dto) {
        return watchTaskService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        watchTaskService.delete(id);
    }
}
