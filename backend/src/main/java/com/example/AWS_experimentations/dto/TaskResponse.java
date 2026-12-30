package com.example.AWS_experimentations.dto;

import com.example.AWS_experimentations.model.TaskPriority;
import com.example.AWS_experimentations.model.TaskStatus;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record TaskResponse(Long id, Long projectId, String projectName, String title, String description,
                           TaskStatus status, TaskPriority priority, LocalDate dueDate,
                           OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
