package com.example.AWS_experimentations.service;

import com.example.AWS_experimentations.dto.DashboardResponse;
import com.example.AWS_experimentations.dto.StatusCount;
import com.example.AWS_experimentations.model.TaskStatus;
import com.example.AWS_experimentations.repository.ProjectRepository;
import com.example.AWS_experimentations.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
@Transactional(readOnly = true)
public class DashboardService {

	private final ProjectRepository projectRepository;
	private final TaskRepository taskRepository;

	public DashboardService(ProjectRepository projectRepository, TaskRepository taskRepository) {
		this.projectRepository = projectRepository;
		this.taskRepository = taskRepository;
	}

	public DashboardResponse get() {
		long projectCount = projectRepository.count();
		long taskCount = taskRepository.count();
		long completed = taskRepository.countByStatus(TaskStatus.DONE);
		long inProgress = taskRepository.countByStatus(TaskStatus.IN_PROGRESS);
		var byStatus = Arrays.stream(TaskStatus.values())
			.map(s -> new StatusCount(s.name(), taskRepository.countByStatus(s)))
			.toList();
		return new DashboardResponse(projectCount, taskCount, completed, inProgress, byStatus);
	}
}
