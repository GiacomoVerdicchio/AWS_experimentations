package com.example.AWS_experimentations.service;

import com.example.AWS_experimentations.dto.TaskRequest;
import com.example.AWS_experimentations.dto.TaskResponse;
import com.example.AWS_experimentations.exception.BadRequestException;
import com.example.AWS_experimentations.exception.ResourceNotFoundException;
import com.example.AWS_experimentations.model.*;
import com.example.AWS_experimentations.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TaskService {

	private final TaskRepository taskRepository;
	private final ProjectService projectService;

	public TaskService(TaskRepository taskRepository, ProjectService projectService) {
		this.taskRepository = taskRepository;
		this.projectService = projectService;
	}

	public List<TaskResponse> list(Long projectId, TaskStatus status, TaskPriority priority,
	                               LocalDate dueBefore, LocalDate dueAfter) {
		if (projectId != null) {
			projectService.requireProject(projectId);
		}
		return taskRepository.findFiltered(projectId, status, priority, dueBefore, dueAfter)
			.stream().map(this::toResponse).toList();
	}

	public TaskResponse get(Long id) {
		return toResponse(requireTask(id));
	}

	public TaskResponse create(TaskRequest request) {
		validate(request, true);
		Project project = projectService.requireProject(request.projectId());
		Task task = new Task();
		apply(task, request, project);
		return toResponse(taskRepository.save(task));
	}

	public TaskResponse update(Long id, TaskRequest request) {
		validate(request, false);
		Task task = requireTask(id);
		Project project = request.projectId() != null ? projectService.requireProject(request.projectId()) : task.getProject();
		apply(task, request, project);
		return toResponse(taskRepository.save(task));
	}

	public void delete(Long id) {
		taskRepository.delete(requireTask(id));
	}

	private Task requireTask(Long id) {
		return taskRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
	}

	private void validate(TaskRequest request, boolean create) {
		if (request == null) throw new BadRequestException("Request body is required");
		if (create && request.projectId() == null) throw new BadRequestException("projectId is required");
		if (request.title() == null || request.title().trim().isEmpty()) throw new BadRequestException("Task title is required");
		if (request.title().trim().length() > 160) throw new BadRequestException("Task title must be <= 160 characters");
	}

	private void apply(Task task, TaskRequest request, Project project) {
		task.setProject(project);
		task.setTitle(request.title().trim());
		task.setDescription(trimToNull(request.description()));
		task.setStatus(request.status() != null ? request.status() : (task.getStatus() != null ? task.getStatus() : TaskStatus.TODO));
		task.setPriority(request.priority() != null ? request.priority() : (task.getPriority() != null ? task.getPriority() : TaskPriority.MEDIUM));
		task.setDueDate(request.dueDate());
	}

	private String trimToNull(String value) {
		if (value == null) return null;
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private TaskResponse toResponse(Task task) {
		return new TaskResponse(
			task.getId(),
			task.getProject().getId(),
			task.getProject().getName(),
			task.getTitle(),
			task.getDescription(),
			task.getStatus(),
			task.getPriority(),
			task.getDueDate(),
			task.getCreatedAt(),
			task.getUpdatedAt()
		);
	}
}
