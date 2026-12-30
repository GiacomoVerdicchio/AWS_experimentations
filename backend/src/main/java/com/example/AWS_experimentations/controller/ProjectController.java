package com.example.AWS_experimentations.controller;

import com.example.AWS_experimentations.dto.ProjectRequest;
import com.example.AWS_experimentations.dto.ProjectResponse;
import com.example.AWS_experimentations.service.ProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

	private static final Logger log = LoggerFactory.getLogger(ProjectController.class);

	private final ProjectService projectService;

	public ProjectController(ProjectService projectService) {
		this.projectService = projectService;
	}

	@GetMapping
	public List<ProjectResponse> list() {
		log.info("GET /api/projects - request received");
		List<ProjectResponse> result = projectService.list();
		log.info("GET /api/projects - response projectsCount={}", result.size());
		return result;
	}

	@GetMapping("/{id}")
	public ProjectResponse get(@PathVariable Long id) {
		log.info("GET /api/projects/{} - request received", id);
		ProjectResponse result = projectService.get(id);
		log.info("GET /api/projects/{} - response found name='{}'", id, result.name());
		return result;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ProjectResponse create(@RequestBody ProjectRequest request) {
		log.info("POST /api/projects - request received name='{}'", request != null ? request.name() : null);
		ProjectResponse created = projectService.create(request);
		log.info("POST /api/projects - created projectId={}", created.id());
		return created;
	}

	@PutMapping("/{id}")
	public ProjectResponse update(@PathVariable Long id, @RequestBody ProjectRequest request) {
		log.info("PUT /api/projects/{} - request received name='{}'", id, request != null ? request.name() : null);
		ProjectResponse updated = projectService.update(id, request);
		log.info("PUT /api/projects/{} - updated", id);
		return updated;
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		log.info("DELETE /api/projects/{} - request received", id);
		projectService.delete(id);
		log.info("DELETE /api/projects/{} - deleted", id);
	}
}
