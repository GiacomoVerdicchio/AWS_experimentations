package com.example.AWS_experimentations.dto;

import java.util.List;

public record DashboardResponse(long projectCount, long taskCount, long completedTasks, long inProgressTasks,
                                List<StatusCount> tasksByStatus) {}
