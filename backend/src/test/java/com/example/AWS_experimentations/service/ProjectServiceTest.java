package com.example.AWS_experimentations.service;

import com.example.AWS_experimentations.dto.ProjectRequest;
import com.example.AWS_experimentations.dto.ProjectResponse;
import com.example.AWS_experimentations.exception.BadRequestException;
import com.example.AWS_experimentations.exception.ResourceNotFoundException;
import com.example.AWS_experimentations.model.Project;
import com.example.AWS_experimentations.repository.ProjectRepository;
import com.example.AWS_experimentations.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

	@Mock
	private ProjectRepository projectRepository;

	@Mock
	private TaskRepository taskRepository;

	@InjectMocks
	private ProjectService projectService;

	@Test
	void list_returnsMappedProjects() {
		Project p = project(1L, "P1", "desc");
		when(projectRepository.findAll()).thenReturn(List.of(p));

		List<ProjectResponse> result = projectService.list();

		assertEquals(1, result.size());
		assertEquals(1L, result.getFirst().id());
		assertEquals("P1", result.getFirst().name());
		assertEquals("desc", result.getFirst().description());
	}

	@Test
	void get_returnsProject() {
		when(projectRepository.findById(1L)).thenReturn(Optional.of(project(1L, "P1", "desc")));

		ProjectResponse result = projectService.get(1L);

		assertEquals(1L, result.id());
		assertEquals("P1", result.name());
	}

	@Test
	void get_throwsWhenMissing() {
		when(projectRepository.findById(99L)).thenReturn(Optional.empty());

		ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> projectService.get(99L));
		assertEquals("Project not found: 99", ex.getMessage());
	}

	@Test
	void create_trimsAndSavesProject() {
		when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
			Project p = inv.getArgument(0);
			p.setId(10L);
			p.setCreatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
			p.setUpdatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
			return p;
		});

		ProjectResponse result = projectService.create(new ProjectRequest("  My Project  ", "  desc  "));

		ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
		verify(projectRepository).save(captor.capture());
		assertEquals("My Project", captor.getValue().getName());
		assertEquals("desc", captor.getValue().getDescription());
		assertEquals(10L, result.id());
		assertEquals("My Project", result.name());
	}

	@Test
	void create_blankDescriptionBecomesNull() {
		when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

		projectService.create(new ProjectRequest("Name", "   "));

		ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
		verify(projectRepository).save(captor.capture());
		assertNull(captor.getValue().getDescription());
	}

	@Test
	void create_rejectsMissingName() {
		BadRequestException ex = assertThrows(BadRequestException.class,
			() -> projectService.create(new ProjectRequest("   ", "d")));
		assertEquals("Project name is required", ex.getMessage());
		verify(projectRepository, never()).save(any());
	}

	@Test
	void create_rejectsTooLongName() {
		String longName = "a".repeat(121);
		BadRequestException ex = assertThrows(BadRequestException.class,
			() -> projectService.create(new ProjectRequest(longName, null)));
		assertEquals("Project name must be <= 120 characters", ex.getMessage());
	}

	@Test
	void update_updatesExistingProject() {
		Project existing = project(1L, "Old", "old");
		when(projectRepository.findById(1L)).thenReturn(Optional.of(existing));
		when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

		ProjectResponse result = projectService.update(1L, new ProjectRequest("New", "new desc"));

		assertEquals("New", result.name());
		assertEquals("new desc", result.description());
		verify(projectRepository).save(existing);
	}

	@Test
	void update_throwsWhenMissing() {
		when(projectRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class,
			() -> projectService.update(1L, new ProjectRequest("Name", null)));
	}

	@Test
	void delete_deletesTasksThenProject() {
		Project existing = project(5L, "P", null);
		when(projectRepository.findById(5L)).thenReturn(Optional.of(existing));
		when(taskRepository.findFiltered(5L, null, null, null, null)).thenReturn(List.of());

		projectService.delete(5L);

		verify(taskRepository).findFiltered(5L, null, null, null, null);
		verify(taskRepository).deleteAll(List.of());
		verify(projectRepository).delete(existing);
	}

	@Test
	void delete_throwsWhenMissing() {
		when(projectRepository.findById(5L)).thenReturn(Optional.empty());

		assertThrows(ResourceNotFoundException.class, () -> projectService.delete(5L));
		verify(projectRepository, never()).delete(any());
	}

	private Project project(Long id, String name, String description) {
		Project p = new Project();
		p.setId(id);
		p.setName(name);
		p.setDescription(description);
		p.setCreatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
		p.setUpdatedAt(OffsetDateTime.parse("2026-01-01T10:00:00Z"));
		return p;
	}
}
