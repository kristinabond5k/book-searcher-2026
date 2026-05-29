package com.example.bookplanner.repository;

import com.example.bookplanner.model.WatchTaskStatus;
import com.example.bookplanner.model.entity.WatchTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WatchTaskRepository extends JpaRepository<WatchTask, Long> {

    List<WatchTask> findByBook_Id(Long bookId);

    List<WatchTask> findByStatus(WatchTaskStatus status);

    List<WatchTask> findByBook_IdAndStatus(Long bookId, WatchTaskStatus status);

    List<WatchTask> findByStatusAndCompletedDateIsNotNullOrderByCompletedDateDesc(WatchTaskStatus status);

    List<WatchTask> findByStatusAndPlannedDateIsNotNullOrderByPlannedDateAsc(WatchTaskStatus status);
}
