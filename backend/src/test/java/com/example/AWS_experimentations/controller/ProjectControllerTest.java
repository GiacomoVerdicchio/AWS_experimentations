package com.example.AWS_experimentations.controller;

import com.example.AWS_experimentations.dto.ProjectRequest;
import com.example.AWS_experimentations.dto.ProjectResponse;
import com.example.AWS_experimentations.exception.ApiExceptionHandler;
import com.example.AWS_experimentations.exception.BadRequestException;
import com.example.AWS_experimentations.exception.ResourceNotFoundException;
import com.example.AWS_experimentations.service.ProjectService;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectController.class)
@Import(ApiExceptionHandler.class)
class ProjectControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private ProjectService projectService;

	@Test
	void list_returnsProjects() throws Exception {
		when(projectService.list()).thenReturn(List.of(
			new ProjectResponse(1L, "P1", "d", OffsetDateTime.parse("2026-01-01T10:00:00Z"), OffsetDateTime.parse("2026-01-01T10:00:00Z"))
		));

		mockMvc.perform(get("/api/projects"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].name").value("P1"))
			.andExpect(jsonPath("$[0].description").value("d"));
	}

	@Test
	void get_returnsProject() throws Exception {
		when(projectService.get(1L)).thenReturn(new ProjectResponse(1L, "P1", "d", null, null));

		mockMvc.perform(get("/api/projects/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.name").value("P1"));
	}

	@Test
	void get_returns404WhenMissing() throws Exception {
		when(projectService.get(99L)).thenThrow(new ResourceNotFoundException("Project not found: 99"));

		mockMvc.perform(get("/api/projects/99"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.error").value("Not Found"))
			.andExpect(jsonPath("$.message").value("Project not found: 99"));
	}

	@Test
	void get_returns400WhenIdTypeInvalid() throws Exception {
		mockMvc.perform(get("/api/projects/abc"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error").value("Bad Request"))
			.andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"));
	}

	@Test
	void create_returnsCreatedProject() throws Exception {
		when(projectService.create(any(ProjectRequest.class)))
			.thenReturn(new ProjectResponse(10L, "New", "desc", null, null));

		mockMvc.perform(post("/api/projects")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new ProjectRequest("New", "desc"))))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(10))
			.andExpect(jsonPath("$.name").value("New"));
	}

	@Test
	void create_returns400OnValidationError() throws Exception {
		when(projectService.create(any(ProjectRequest.class)))
			.thenThrow(new BadRequestException("Project name is required"));

		mockMvc.perform(post("/api/projects")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new ProjectRequest(" ", null))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error").value("Bad Request"))
			.andExpect(jsonPath("$.message").value("Project name is required"));
	}

	@Test
	void update_returnsUpdatedProject() throws Exception {
		when(projectService.update(eq(1L), any(ProjectRequest.class)))
			.thenReturn(new ProjectResponse(1L, "Updated", "d2", null, null));

		mockMvc.perform(put("/api/projects/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(new ProjectRequest("Updated", "d2"))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.name").value("Updated"));
	}

	@Test
	void delete_returnsNoContent() throws Exception {
		mockMvc.perform(delete("/api/projects/1"))
			.andExpect(status().isNoContent());

		verify(projectService).delete(1L);
	}
}

