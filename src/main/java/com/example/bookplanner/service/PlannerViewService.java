package com.example.bookplanner.service;

import com.example.bookplanner.dto.PlannerDayDto;
import com.example.bookplanner.dto.PlannerItemDto;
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
public class PlannerViewService {

    private final WatchTaskRepository watchTaskRepository;

    public PlannerViewService(WatchTaskRepository watchTaskRepository) {
        this.watchTaskRepository = watchTaskRepository;
    }

    @Transactional(readOnly = true)
    public List<PlannerDayDto> listPlannedByDate() {
        List<WatchTask> tasks = watchTaskRepository.findByStatusAndPlannedDateIsNotNullOrderByPlannedDateAsc(
                WatchTaskStatus.PLANNED);
        Map<LocalDate, List<WatchTask>> grouped = tasks.stream()
                .collect(Collectors.groupingBy(WatchTask::getPlannedDate, TreeMap::new, Collectors.toList()));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new PlannerDayDto(
                        e.getKey(),
                        e.getValue().stream()
                                .sorted(Comparator.comparing(t -> t.getBook().getTitle(), String.CASE_INSENSITIVE_ORDER))
                                .map(this::toPlannerItem)
                                .toList()))
                .toList();
    }

    private PlannerItemDto toPlannerItem(WatchTask t) {
        return new PlannerItemDto(
                t.getId(),
                t.getBook().getId(),
                t.getBook().getTitle(),
                t.getBook().getPosterUrl(),
                t.getBook().getTotalPages(),
                t.getReviewNote()
        );
    }
}
