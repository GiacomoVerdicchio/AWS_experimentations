package com.example.AWS_experimentations.service;

import com.example.AWS_experimentations.dto.TaskRequest;
import com.example.AWS_experimentations.dto.TaskResponse;
import com.example.AWS_experimentations.exception.BadRequestException;
import com.example.AWS_experimentations.exception.ResourceNotFoundException;
import com.example.AWS_experimentations.model.*;
import com.example.AWS_experimentations.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class TaskService {

	private static final Logger log = LoggerFactory.getLogger(TaskService.class);

	private final TaskRepository taskRepository;
	private final ProjectService projectService;

	public TaskService(TaskRepository taskRepository, ProjectService projectService) {
		this.taskRepository = taskRepository;
		this.projectService = projectService;
	}

	public List<TaskResponse> list(Long projectId, TaskStatus status, TaskPriority priority,
	                               LocalDate dueBefore, LocalDate dueAfter) {
		log.info("TaskService.list - filters projectId={}, status={}, priority={}, dueBefore={}, dueAfter={}",
			projectId, status, priority, dueBefore, dueAfter);
		if (projectId != null) {
			projectService.requireProject(projectId);
		}
		List<TaskResponse> result = taskRepository.findFiltered(projectId, status, priority, dueBefore, dueAfter)
			.stream().map(this::toResponse).toList();
		log.info("TaskService.list - found {} tasks", result.size());
		return result;
	}

	public TaskResponse get(Long id) {
		log.debug("TaskService.get - loading taskId={}", id);
		Task task = requireTask(id);
		log.info("TaskService.get - loaded taskId={} projectId={} status={}", task.getId(), task.getProject().getId(), task.getStatus());
		return toResponse(task);
	}

	public TaskResponse create(TaskRequest request) {
		validate(request, true);
		Project project = projectService.requireProject(request.projectId());
		Task task = new Task();
		apply(task, request, project);
		log.info("TaskService.create - creating task projectId={} title='{}' status={} priority={} dueDate={}",
			project.getId(), task.getTitle(), task.getStatus(), task.getPriority(), task.getDueDate());
		Task saved = taskRepository.save(task);
		log.info("TaskService.create - created taskId={} projectId={}", saved.getId(), project.getId());
		return toResponse(saved);
	}

	public TaskResponse update(Long id, TaskRequest request) {
		validate(request, false);
		Task task = requireTask(id);
		Project project = request.projectId() != null ? projectService.requireProject(request.projectId()) : task.getProject();
		log.info("TaskService.update - updating taskId={} oldProjectId={} newProjectId={} oldStatus={} newStatus={}",
			id, task.getProject().getId(), project.getId(), task.getStatus(), request.status());
		apply(task, request, project);
		Task saved = taskRepository.save(task);
		log.info("TaskService.update - updated taskId={} projectId={} status={}", saved.getId(), saved.getProject().getId(), saved.getStatus());
		return toResponse(saved);
	}

	public void delete(Long id) {
		Task task = requireTask(id);
		log.info("TaskService.delete - deleting taskId={} projectId={}", task.getId(), task.getProject().getId());
		taskRepository.delete(task);
		log.info("TaskService.delete - deleted taskId={}", id);
	}

	private Task requireTask(Long id) {
		return taskRepository.findById(id)
			.orElseThrow(() -> {
				log.warn("TaskService.requireTask - task not found taskId={}", id);
				return new ResourceNotFoundException("Task not found: " + id);
			});
	}

	private void validate(TaskRequest request, boolean create) {
		if (request == null) {
			log.warn("TaskService.validate - invalid request: body is null");
			throw new BadRequestException("Request body is required");
		}
		if (create && request.projectId() == null) {
			log.warn("TaskService.validate - invalid create request: missing projectId");
			throw new BadRequestException("projectId is required");
		}
		if (request.title() == null || request.title().trim().isEmpty()) {
			log.warn("TaskService.validate - invalid request: missing title (projectId={})", request.projectId());
			throw new BadRequestException("Task title is required");
		}
		if (request.title().trim().length() > 160) {
			log.warn("TaskService.validate - invalid request: title too long (length={}, projectId={})", request.title().trim().length(), request.projectId());
			throw new BadRequestException("Task title must be <= 160 characters");
		}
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
