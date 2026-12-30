package com.example.AWS_experimentations.controller;

import com.example.AWS_experimentations.dto.DashboardResponse;
import com.example.AWS_experimentations.dto.StatusCount;
import com.example.AWS_experimentations.exception.ApiExceptionHandler;
import com.example.AWS_experimentations.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
@Import(ApiExceptionHandler.class)
class DashboardControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private DashboardService dashboardService;

	@Test
	void get_returnsDashboard() throws Exception {
		when(dashboardService.get()).thenReturn(new DashboardResponse(
			2, 5, 1, 2,
			List.of(new StatusCount("TODO", 2), new StatusCount("IN_PROGRESS", 2), new StatusCount("DONE", 1))
		));

		mockMvc.perform(get("/api/dashboard"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.projectCount").value(2))
			.andExpect(jsonPath("$.taskCount").value(5))
			.andExpect(jsonPath("$.completedTasks").value(1))
			.andExpect(jsonPath("$.inProgressTasks").value(2))
			.andExpect(jsonPath("$.tasksByStatus[0].status").value("TODO"))
			.andExpect(jsonPath("$.tasksByStatus[0].count").value(2));
	}
}
