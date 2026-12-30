package com.example.AWS_experimentations.repository;

import com.example.AWS_experimentations.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {
}
