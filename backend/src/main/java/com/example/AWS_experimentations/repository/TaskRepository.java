package com.example.AWS_experimentations.repository;

import com.example.AWS_experimentations.model.Task;
import com.example.AWS_experimentations.model.TaskPriority;
import com.example.AWS_experimentations.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

	@Query("""
		select t from Task t
		where (:projectId is null or t.project.id = :projectId)
		  and (:status is null or t.status = :status)
		  and (:priority is null or t.priority = :priority)
		  and (:dueBefore is null or t.dueDate <= :dueBefore)
		  and (:dueAfter is null or t.dueDate >= :dueAfter)
		order by t.createdAt desc
	""")
	List<Task> findFiltered(@Param("projectId") Long projectId,
	                        @Param("status") TaskStatus status,
	                        @Param("priority") TaskPriority priority,
	                        @Param("dueBefore") LocalDate dueBefore,
	                        @Param("dueAfter") LocalDate dueAfter);

	long countByStatus(TaskStatus status);
}
