package com.example.AWS_experimentations.service;

import com.example.AWS_experimentations.dto.ProjectRequest;
import com.example.AWS_experimentations.dto.ProjectResponse;
import com.example.AWS_experimentations.model.Project;
import com.example.AWS_experimentations.repository.ProjectRepository;
import com.example.AWS_experimentations.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectService {

	private final ProjectRepository projectRepository;
	private final TaskRepository taskRepository;

	public ProjectService(ProjectRepository projectRepository, TaskRepository taskRepository) {
		this.projectRepository = projectRepository;
		this.taskRepository = taskRepository;
	}

	public List<ProjectResponse> list() {
		return projectRepository.findAll().stream().map(this::toResponse).toList();
	}

	public ProjectResponse get(Long id) {
		return toResponse(requireProject(id));
	}

	public ProjectResponse create(ProjectRequest request) {
		validateProject(request);
		Project project = new Project();
		project.setName(request.name().trim());
		project.setDescription(trimToNull(request.description()));
		return toResponse(projectRepository.save(project));
	}

	public ProjectResponse update(Long id, ProjectRequest request) {
		validateProject(request);
		Project project = requireProject(id);
		project.setName(request.name().trim());
		project.setDescription(trimToNull(request.description()));
		return toResponse(projectRepository.save(project));
	}

	public void delete(Long id) {
		Project project = requireProject(id);
		// delete project tasks first to keep behavior explicit regardless of FK cascade
		taskRepository.deleteAll(taskRepository.findFiltered(project.getId(), null, null, null, null));
		projectRepository.delete(project);
	}

	public Project requireProject(Long id) {
		return projectRepository.findById(id)
			.orElseThrow(() -> new com.example.AWS_experimentations.exception.ResourceNotFoundException("Project not found: " + id));
	}

	private void validateProject(ProjectRequest request) {
		if (request == null || request.name() == null || request.name().trim().isEmpty()) {
			throw new com.example.AWS_experimentations.exception.BadRequestException("Project name is required");
		}
		if (request.name().trim().length() > 120) {
			throw new com.example.AWS_experimentations.exception.BadRequestException("Project name must be <= 120 characters");
		}
	}

	private String trimToNull(String value) {
		if (value == null) return null;
		String trimmed = value.trim();
		return trimmed.isEmpty() ? null : trimmed;
	}

	private ProjectResponse toResponse(Project project) {
		return new ProjectResponse(project.getId(), project.getName(), project.getDescription(),
			project.getCreatedAt(), project.getUpdatedAt());
	}
}
