package com.example.AWS_experimentations.controller;

import com.example.AWS_experimentations.dto.TaskRequest;
import com.example.AWS_experimentations.dto.TaskResponse;
import com.example.AWS_experimentations.exception.ApiExceptionHandler;
import com.example.AWS_experimentations.exception.BadRequestException;
import com.example.AWS_experimentations.exception.ResourceNotFoundException;
import com.example.AWS_experimentations.model.TaskPriority;
import com.example.AWS_experimentations.model.TaskStatus;
import com.example.AWS_experimentations.service.TaskService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
@Import(ApiExceptionHandler.class)
class TaskControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private TaskService taskService;

	@Test
	void list_returnsTasks() throws Exception {
		when(taskService.list(null, null, null, null, null)).thenReturn(List.of(sampleTask()));

		mockMvc.perform(get("/api/tasks"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].projectId").value(10))
			.andExpect(jsonPath("$[0].status").value("TODO"));
	}

	@Test
	void list_passesFiltersToService() throws Exception {
		when(taskService.list(10L, TaskStatus.DONE, TaskPriority.HIGH, LocalDate.of(2026, 1, 31), LocalDate.of(2026, 1, 1)))
			.thenReturn(List.of(sampleTask()));

		mockMvc.perform(get("/api/tasks")
				.param("projectId", "10")
				.param("status", "DONE")
				.param("priority", "HIGH")
				.param("dueBefore", "2026-01-31")
				.param("dueAfter", "2026-01-01"))
			.andExpect(status().isOk());

		verify(taskService).list(10L, TaskStatus.DONE, TaskPriority.HIGH, LocalDate.of(2026, 1, 31), LocalDate.of(2026, 1, 1));
	}

	@Test
	void list_returns400OnInvalidEnum() throws Exception {
		mockMvc.perform(get("/api/tasks").param("status", "BAD"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error").value("Bad Request"))
			.andExpect(jsonPath("$.message").value("Invalid value for parameter 'status'"));

		verify(taskService, never()).list(any(), any(), any(), any(), any());
	}

	@Test
	void get_returnsTask() throws Exception {
		when(taskService.get(1L)).thenReturn(sampleTask());

		mockMvc.perform(get("/api/tasks/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.title").value("Task 1"));
	}

	@Test
	void get_returns404WhenMissing() throws Exception {
		when(taskService.get(99L)).thenThrow(new ResourceNotFoundException("Task not found: 99"));

		mockMvc.perform(get("/api/tasks/99"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.message").value("Task not found: 99"));
	}

	@Test
	void create_returnsCreatedTask() throws Exception {
		when(taskService.create(any(TaskRequest.class))).thenReturn(sampleTask());
		TaskRequest req = new TaskRequest(10L, "Task 1", "desc", TaskStatus.TODO, TaskPriority.MEDIUM, LocalDate.of(2026, 2, 1));

		mockMvc.perform(post("/api/tasks")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.projectId").value(10));
	}

	@Test
	void create_returns400OnValidationError() throws Exception {
		when(taskService.create(any(TaskRequest.class))).thenThrow(new BadRequestException("projectId is required"));
		TaskRequest req = new TaskRequest(null, "Task 1", null, null, null, null);

		mockMvc.perform(post("/api/tasks")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("projectId is required"));
	}

	@Test
	void update_returnsUpdatedTask() throws Exception {
		when(taskService.update(eq(1L), any(TaskRequest.class))).thenReturn(sampleTask());
		TaskRequest req = new TaskRequest(10L, "Task 1", "desc", TaskStatus.DONE, TaskPriority.HIGH, null);

		mockMvc.perform(put("/api/tasks/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void delete_returnsNoContent() throws Exception {
		mockMvc.perform(delete("/api/tasks/1"))
			.andExpect(status().isNoContent());

		verify(taskService).delete(1L);
	}

	private TaskResponse sampleTask() {
		return new TaskResponse(1L, 10L, "Project", "Task 1", "desc", TaskStatus.TODO, TaskPriority.MEDIUM,
			LocalDate.of(2026, 2, 1), OffsetDateTime.parse("2026-01-01T10:00:00Z"), OffsetDateTime.parse("2026-01-01T10:00:00Z"));
	}
}

