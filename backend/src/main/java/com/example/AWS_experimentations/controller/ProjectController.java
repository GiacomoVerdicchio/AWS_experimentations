package com.example.AWS_experimentations.controller;

import com.example.AWS_experimentations.dto.ProjectRequest;
import com.example.AWS_experimentations.dto.ProjectResponse;
import com.example.AWS_experimentations.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

	private final ProjectService projectService;

	public ProjectController(ProjectService projectService) {
		this.projectService = projectService;
	}

	@GetMapping
	public List<ProjectResponse> list() {
		return projectService.list();
	}

	@GetMapping("/{id}")
	public ProjectResponse get(@PathVariable Long id) {
		return projectService.get(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ProjectResponse create(@RequestBody ProjectRequest request) {
		return projectService.create(request);
	}

	@PutMapping("/{id}")
	public ProjectResponse update(@PathVariable Long id, @RequestBody ProjectRequest request) {
		return projectService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		projectService.delete(id);
	}
}
