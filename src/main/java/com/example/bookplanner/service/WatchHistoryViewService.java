package com.example.bookplanner.service;

import com.example.bookplanner.dto.HistoryDayDto;
import com.example.bookplanner.dto.HistoryItemDto;
import com.example.bookplanner.model.WatchTaskStatus;
import com.example.bookplanner.model.entity.WatchTask;
import com.example.bookplanner.repository.WatchTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class WatchHistoryViewService {

    private final WatchTaskRepository watchTaskRepository;

    public WatchHistoryViewService(WatchTaskRepository watchTaskRepository) {
        this.watchTaskRepository = watchTaskRepository;
    }

    @Transactional(readOnly = true)
    public List<HistoryDayDto> listHistoryByCompletedDate() {
        List<WatchTask> tasks = watchTaskRepository.findByStatusAndCompletedDateIsNotNullOrderByCompletedDateDesc(
                WatchTaskStatus.WATCHED);
        Map<LocalDate, List<WatchTask>> grouped = tasks.stream()
                .collect(Collectors.groupingBy(WatchTask::getCompletedDate, () -> new TreeMap<>(Comparator.reverseOrder()),
                        Collectors.toList()));

        return grouped.entrySet().stream()
                .map(e -> new HistoryDayDto(
                        e.getKey(),
                        e.getValue().stream()
                                .sorted(Comparator.comparing(t -> t.getBook().getTitle(), String.CASE_INSENSITIVE_ORDER))
                                .map(this::toHistoryItem)
                                .toList()))
                .toList();
    }

    private HistoryItemDto toHistoryItem(WatchTask t) {
        return new HistoryItemDto(
                t.getId(),
                t.getBook().getId(),
                t.getBook().getTitle(),
                t.getBook().getPosterUrl(),
                t.getReviewNote()
        );
    }
}
