package com.example.AWS_experimentations.service;

import com.example.AWS_experimentations.dto.ProjectRequest;
import com.example.AWS_experimentations.dto.ProjectResponse;
import com.example.AWS_experimentations.model.Project;
import com.example.AWS_experimentations.repository.ProjectRepository;
import com.example.AWS_experimentations.repository.TaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectService {

	private static final Logger log = LoggerFactory.getLogger(ProjectService.class);

	private final ProjectRepository projectRepository;
	private final TaskRepository taskRepository;

	public ProjectService(ProjectRepository projectRepository, TaskRepository taskRepository) {
		this.projectRepository = projectRepository;
		this.taskRepository = taskRepository;
	}

	public List<ProjectResponse> list() {
		log.debug("ProjectService.list - querying all projects");
		List<ProjectResponse> result = projectRepository.findAll().stream().map(this::toResponse).toList();
		log.info("ProjectService.list - found {} projects", result.size());
		return result;
	}

	public ProjectResponse get(Long id) {
		log.debug("ProjectService.get - loading projectId={}", id);
		Project project = requireProject(id);
		log.info("ProjectService.get - loaded projectId={} name='{}'", project.getId(), project.getName());
		return toResponse(project);
	}

	public ProjectResponse create(ProjectRequest request) {
		validateProject(request);
		Project project = new Project();
		project.setName(request.name().trim());
		project.setDescription(trimToNull(request.description()));
		log.info("ProjectService.create - creating project name='{}'", project.getName());
		Project saved = projectRepository.save(project);
		log.info("ProjectService.create - created projectId={}", saved.getId());
		return toResponse(saved);
	}

	public ProjectResponse update(Long id, ProjectRequest request) {
		validateProject(request);
		Project project = requireProject(id);
		log.info("ProjectService.update - updating projectId={} oldName='{}' newName='{}'", id, project.getName(), request.name().trim());
		project.setName(request.name().trim());
		project.setDescription(trimToNull(request.description()));
		Project saved = projectRepository.save(project);
		log.info("ProjectService.update - updated projectId={}", saved.getId());
		return toResponse(saved);
	}

	public void delete(Long id) {
		Project project = requireProject(id);
		log.info("ProjectService.delete - deleting projectId={} name='{}'", project.getId(), project.getName());
		// delete project tasks first to keep behavior explicit regardless of FK cascade
		var tasks = taskRepository.findFiltered(project.getId(), null, null, null, null);
		log.info("ProjectService.delete - deleting {} tasks for projectId={}", tasks.size(), project.getId());
		taskRepository.deleteAll(tasks);
		projectRepository.delete(project);
		log.info("ProjectService.delete - deleted projectId={}", project.getId());
	}

	public Project requireProject(Long id) {
		return projectRepository.findById(id)
			.orElseThrow(() -> {
				log.warn("ProjectService.requireProject - project not found projectId={}", id);
				return new com.example.AWS_experimentations.exception.ResourceNotFoundException("Project not found: " + id);
			});
	}

	private void validateProject(ProjectRequest request) {
		if (request == null || request.name() == null || request.name().trim().isEmpty()) {
			log.warn("ProjectService.validateProject - invalid request: missing name");
			throw new com.example.AWS_experimentations.exception.BadRequestException("Project name is required");
		}
		if (request.name().trim().length() > 120) {
			log.warn("ProjectService.validateProject - invalid request: name too long (length={})", request.name().trim().length());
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
