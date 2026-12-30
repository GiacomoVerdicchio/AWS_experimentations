package com.example.AWS_experimentations.controller;

import com.example.AWS_experimentations.dto.TaskRequest;
import com.example.AWS_experimentations.dto.TaskResponse;
import com.example.AWS_experimentations.model.TaskPriority;
import com.example.AWS_experimentations.model.TaskStatus;
import com.example.AWS_experimentations.service.TaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

	private static final Logger log = LoggerFactory.getLogger(TaskController.class);

	private final TaskService taskService;

	public TaskController(TaskService taskService) {
		this.taskService = taskService;
	}

	@GetMapping
	public List<TaskResponse> list(
		@RequestParam(required = false) Long projectId,
		@RequestParam(required = false) TaskStatus status,
		@RequestParam(required = false) TaskPriority priority,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueBefore,
		@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueAfter
	) {
		log.info("GET /api/tasks - request received projectId={}, status={}, priority={}, dueBefore={}, dueAfter={}",
			projectId, status, priority, dueBefore, dueAfter);
		List<TaskResponse> result = taskService.list(projectId, status, priority, dueBefore, dueAfter);
		log.info("GET /api/tasks - response tasksCount={}", result.size());
		return result;
	}

	@GetMapping("/{id}")
	public TaskResponse get(@PathVariable Long id) {
		log.info("GET /api/tasks/{} - request received", id);
		TaskResponse result = taskService.get(id);
		log.info("GET /api/tasks/{} - response found projectId={}, status={}", id, result.projectId(), result.status());
		return result;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TaskResponse create(@RequestBody TaskRequest request) {
		log.info("POST /api/tasks - request received projectId={}, title='{}', status={}, priority={}",
			request != null ? request.projectId() : null,
			request != null ? request.title() : null,
			request != null ? request.status() : null,
			request != null ? request.priority() : null);
		TaskResponse created = taskService.create(request);
		log.info("POST /api/tasks - created taskId={} projectId={}", created.id(), created.projectId());
		return created;
	}

	@PutMapping("/{id}")
	public TaskResponse update(@PathVariable Long id, @RequestBody TaskRequest request) {
		log.info("PUT /api/tasks/{} - request received projectId={}, title='{}', status={}, priority={}",
			id,
			request != null ? request.projectId() : null,
			request != null ? request.title() : null,
			request != null ? request.status() : null,
			request != null ? request.priority() : null);
		TaskResponse updated = taskService.update(id, request);
		log.info("PUT /api/tasks/{} - updated projectId={}, status={}", id, updated.projectId(), updated.status());
		return updated;
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		log.info("DELETE /api/tasks/{} - request received", id);
		taskService.delete(id);
		log.info("DELETE /api/tasks/{} - deleted", id);
	}
}
