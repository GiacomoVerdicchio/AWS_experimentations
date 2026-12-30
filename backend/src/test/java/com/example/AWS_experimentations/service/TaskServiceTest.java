package com.example.AWS_experimentations.service;

import com.example.AWS_experimentations.dto.TaskRequest;
import com.example.AWS_experimentations.dto.TaskResponse;
import com.example.AWS_experimentations.exception.BadRequestException;
import com.example.AWS_experimentations.exception.ResourceNotFoundException;
import com.example.AWS_experimentations.model.*;
import com.example.AWS_experimentations.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

	@Mock
	private TaskRepository taskRepository;

	@Mock
	private ProjectService projectService;

	@InjectMocks
	private TaskService taskService;

	@Test
	void list_withoutProjectId_doesNotValidateProject() {
		Task task = task(1L, project(10L, "P"), "T1");
		when(taskRepository.findFiltered(null, TaskStatus.TODO, null, null, null)).thenReturn(List.of(task));

		List<TaskResponse> result = taskService.list(null, TaskStatus.TODO, null, null, null);

		assertEquals(1, result.size());
		assertEquals("T1", result.getFirst().title());
		verify(projectService, never()).requireProject(any());
	}

	@Test
	void list_withProjectId_validatesProjectExists() {
		when(projectService.requireProject(10L)).thenReturn(project(10L, "P"));
		when(taskRepository.findFiltered(10L, null, null, null, null)).thenReturn(List.of());

		taskService.list(10L, null, null, null, null);

		verify(projectService).requireProject(10L);
		verify(taskRepository).findFiltered(10L, null, null, null, null);
	}

	@Test
	void get_returnsTask() {
		when(taskRepository.findById(1L)).thenReturn(Optional.of(task(1L, project(10L, "P"), "Task")));

		TaskResponse result = taskService.get(1L);

		assertEquals(1L, result.id());
		assertEquals(10L, result.projectId());
		assertEquals("P", result.projectName());
	}

	@Test
	void get_throwsWhenMissing() {
		when(taskRepository.findById(1L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> taskService.get(1L));
	}

	@Test
	void create_createsTaskWithDefaultsAndTrim() {
		Project project = project(10L, "P");
		when(projectService.requireProject(10L)).thenReturn(project);
		when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
			Task t = inv.getArgument(0);
			t.setId(99L);
			t.setCreatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
			t.setUpdatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
			return t;
		});

		TaskRequest req = new TaskRequest(10L, "  My Task  ", "  desc  ", null, null, LocalDate.of(2026, 2, 1));
		TaskResponse result = taskService.create(req);

		ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
		verify(taskRepository).save(captor.capture());
		Task saved = captor.getValue();
		assertEquals("My Task", saved.getTitle());
		assertEquals("desc", saved.getDescription());
		assertEquals(TaskStatus.TODO, saved.getStatus());
		assertEquals(TaskPriority.MEDIUM, saved.getPriority());
		assertEquals(LocalDate.of(2026, 2, 1), saved.getDueDate());
		assertEquals(99L, result.id());
	}

	@Test
	void create_requiresProjectId() {
		BadRequestException ex = assertThrows(BadRequestException.class,
			() -> taskService.create(new TaskRequest(null, "Title", null, null, null, null)));
		assertEquals("projectId is required", ex.getMessage());
		verify(taskRepository, never()).save(any());
	}

	@Test
	void create_requiresTitle() {
		BadRequestException ex = assertThrows(BadRequestException.class,
			() -> taskService.create(new TaskRequest(1L, "  ", null, null, null, null)));
		assertEquals("Task title is required", ex.getMessage());
	}

	@Test
	void create_rejectsTooLongTitle() {
		String longTitle = "a".repeat(161);
		BadRequestException ex = assertThrows(BadRequestException.class,
			() -> taskService.create(new TaskRequest(1L, longTitle, null, null, null, null)));
		assertEquals("Task title must be <= 160 characters", ex.getMessage());
	}

	@Test
	void update_updatesFieldsAndCanMoveProject() {
		Project oldProject = project(10L, "Old");
		Project newProject = project(20L, "New");
		Task existing = task(1L, oldProject, "Old title");
		existing.setStatus(TaskStatus.TODO);
		existing.setPriority(TaskPriority.LOW);

		when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(projectService.requireProject(20L)).thenReturn(newProject);
		when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

		TaskRequest req = new TaskRequest(20L, "New title", null, TaskStatus.DONE, TaskPriority.HIGH, null);
		TaskResponse result = taskService.update(1L, req);

		assertEquals(20L, result.projectId());
		assertEquals("New", result.projectName());
		assertEquals("New title", result.title());
		assertEquals(TaskStatus.DONE, result.status());
		assertEquals(TaskPriority.HIGH, result.priority());
		assertNull(result.description());
	}

	@Test
	void update_keepsExistingProjectWhenProjectIdNull() {
		Project project = project(10L, "P");
		Task existing = task(1L, project, "Old");
		when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

		TaskResponse result = taskService.update(1L, new TaskRequest(null, "Updated", "d", TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM, null));

		assertEquals(10L, result.projectId());
		verify(projectService, never()).requireProject(any());
	}

	@Test
	void update_throwsWhenMissing() {
		when(taskRepository.findById(1L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class,
			() -> taskService.update(1L, new TaskRequest(1L, "t", null, null, null, null)));
	}

	@Test
	void delete_deletesExistingTask() {
		Task existing = task(1L, project(10L, "P"), "T");
		when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));

		taskService.delete(1L);

		verify(taskRepository).delete(existing);
	}

	@Test
	void delete_throwsWhenMissing() {
		when(taskRepository.findById(1L)).thenReturn(Optional.empty());
		assertThrows(ResourceNotFoundException.class, () -> taskService.delete(1L));
	}

	private Project project(Long id, String name) {
		Project p = new Project();
		p.setId(id);
		p.setName(name);
		p.setCreatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
		p.setUpdatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
		return p;
	}

	private Task task(Long id, Project project, String title) {
		Task t = new Task();
		t.setId(id);
		t.setProject(project);
		t.setTitle(title);
		t.setDescription("desc");
		t.setStatus(TaskStatus.TODO);
		t.setPriority(TaskPriority.MEDIUM);
		t.setCreatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
		t.setUpdatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
		return t;
	}
}
