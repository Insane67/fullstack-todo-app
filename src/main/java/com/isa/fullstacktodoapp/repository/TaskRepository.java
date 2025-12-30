package com.isa.fullstacktodoapp.repository;


import com.isa.fullstacktodoapp.model.Task;
import com.isa.fullstacktodoapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByUserAndDueDate(User user, LocalDate dueDate);

    List<Task> findByUserAndDueDateAndCompleted(User user, LocalDate dueDate, Boolean completed);

    Task findByUserAndId(User user, Long id);

    List<Task> findByUser(User user);

    Task getById(Long id);

    int countByCompleted(boolean completed);

}
