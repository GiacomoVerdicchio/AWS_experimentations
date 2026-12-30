package com.example.AWS_experimentations.controller;

import com.example.AWS_experimentations.dto.DashboardResponse;
import com.example.AWS_experimentations.service.DashboardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

	private static final Logger log = LoggerFactory.getLogger(DashboardController.class);

	private final DashboardService dashboardService;

	public DashboardController(DashboardService dashboardService) {
		this.dashboardService = dashboardService;
	}

	@GetMapping
	public DashboardResponse get() {
		log.info("GET /api/dashboard - request received");
		DashboardResponse response = dashboardService.get();
		log.info("GET /api/dashboard - response projectCount={}, taskCount={}, completedTasks={}, inProgressTasks={}",
			response.projectCount(), response.taskCount(), response.completedTasks(), response.inProgressTasks());
		return response;
	}
}
