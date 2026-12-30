package com.example.AWS_experimentations.service;

import com.example.AWS_experimentations.dto.DashboardResponse;
import com.example.AWS_experimentations.dto.StatusCount;
import com.example.AWS_experimentations.model.TaskStatus;
import com.example.AWS_experimentations.repository.ProjectRepository;
import com.example.AWS_experimentations.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

	@Mock
	private ProjectRepository projectRepository;

	@Mock
	private TaskRepository taskRepository;

	@InjectMocks
	private DashboardService dashboardService;

	@Test
	void get_returnsAggregatedCounts() {
		when(projectRepository.count()).thenReturn(3L);
		when(taskRepository.count()).thenReturn(8L);
		when(taskRepository.countByStatus(TaskStatus.DONE)).thenReturn(2L);
		when(taskRepository.countByStatus(TaskStatus.IN_PROGRESS)).thenReturn(4L);
		when(taskRepository.countByStatus(TaskStatus.TODO)).thenReturn(2L);

		DashboardResponse response = dashboardService.get();

		assertEquals(3L, response.projectCount());
		assertEquals(8L, response.taskCount());
		assertEquals(2L, response.completedTasks());
		assertEquals(4L, response.inProgressTasks());
		assertEquals(3, response.tasksByStatus().size());
		assertEquals(new StatusCount("TODO", 2L), response.tasksByStatus().get(0));
		assertEquals(new StatusCount("IN_PROGRESS", 4L), response.tasksByStatus().get(1));
		assertEquals(new StatusCount("DONE", 2L), response.tasksByStatus().get(2));

		verify(projectRepository).count();
		verify(taskRepository).count();
		// DONE/IN_PROGRESS are also included in the tasksByStatus aggregation
		verify(taskRepository, atLeastOnce()).countByStatus(TaskStatus.TODO);
		verify(taskRepository, atLeastOnce()).countByStatus(TaskStatus.IN_PROGRESS);
		verify(taskRepository, atLeastOnce()).countByStatus(TaskStatus.DONE);
	}
}
