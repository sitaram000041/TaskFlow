package com.sitaram.taskmanager.repository;

import com.sitaram.taskmanager.model.Task;
import com.sitaram.taskmanager.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Spring Data JPA repository. The basic save/find/delete methods
 * come from JpaRepository, so no boilerplate code is needed.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
            select t from Task t
            where (:status is null or t.status = :status)
              and (:q is null or lower(t.title) like lower(concat('%', :q, '%'))
                   or lower(coalesce(t.description, '')) like lower(concat('%', :q, '%')))
            """)
    List<Task> search(@Param("status") TaskStatus status, @Param("q") String q);

    long countByStatus(TaskStatus status);

    long countByStatusAndDueDateBefore(TaskStatus status, LocalDate date);
}
