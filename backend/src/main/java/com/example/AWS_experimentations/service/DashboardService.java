package com.example.AWS_experimentations.service;

import com.example.AWS_experimentations.dto.DashboardResponse;
import com.example.AWS_experimentations.dto.StatusCount;
import com.example.AWS_experimentations.model.TaskStatus;
import com.example.AWS_experimentations.repository.ProjectRepository;
import com.example.AWS_experimentations.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
@Transactional(readOnly = true)
public class DashboardService {

	private static final Logger log = LoggerFactory.getLogger(DashboardService.class);

	private final ProjectRepository projectRepository;
	private final TaskRepository taskRepository;

	public DashboardService(ProjectRepository projectRepository, TaskRepository taskRepository) {
		this.projectRepository = projectRepository;
		this.taskRepository = taskRepository;
	}

	public DashboardResponse get() {
		log.info("DashboardService.get - computing dashboard metrics");
		long projectCount = projectRepository.count();
		long taskCount = taskRepository.count();
		long completed = taskRepository.countByStatus(TaskStatus.DONE);
		long inProgress = taskRepository.countByStatus(TaskStatus.IN_PROGRESS);
		var byStatus = Arrays.stream(TaskStatus.values())
			.map(s -> new StatusCount(s.name(), taskRepository.countByStatus(s)))
			.toList();
		log.info("DashboardService.get - projectCount={}, taskCount={}, completed={}, inProgress={}", projectCount, taskCount, completed, inProgress);
		return new DashboardResponse(projectCount, taskCount, completed, inProgress, byStatus);
	}
}
