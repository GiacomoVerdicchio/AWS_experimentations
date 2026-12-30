package com.example.AWS_experimentations.controller;

import com.example.AWS_experimentations.dto.TaskRequest;
import com.example.AWS_experimentations.dto.TaskResponse;
import com.example.AWS_experimentations.model.TaskPriority;
import com.example.AWS_experimentations.model.TaskStatus;
import com.example.AWS_experimentations.service.TaskService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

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
		return taskService.list(projectId, status, priority, dueBefore, dueAfter);
	}

	@GetMapping("/{id}")
	public TaskResponse get(@PathVariable Long id) {
		return taskService.get(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public TaskResponse create(@RequestBody TaskRequest request) {
		return taskService.create(request);
	}

	@PutMapping("/{id}")
	public TaskResponse update(@PathVariable Long id, @RequestBody TaskRequest request) {
		return taskService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		taskService.delete(id);
	}
}
