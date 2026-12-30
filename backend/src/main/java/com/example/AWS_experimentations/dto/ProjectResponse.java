package com.example.AWS_experimentations.dto;

import java.time.OffsetDateTime;

public record ProjectResponse(Long id, String name, String description,
                              OffsetDateTime createdAt, OffsetDateTime updatedAt) {}
