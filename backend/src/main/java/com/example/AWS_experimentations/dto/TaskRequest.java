package com.example.AWS_experimentations.dto;

import com.example.AWS_experimentations.model.TaskPriority;
import com.example.AWS_experimentations.model.TaskStatus;
import java.time.LocalDate;

public record TaskRequest(Long projectId, String title, String description,
                          TaskStatus status, TaskPriority priority, LocalDate dueDate) {}
