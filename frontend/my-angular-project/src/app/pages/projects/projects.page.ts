import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Project, ProjectRequest } from '../../models/api.models';
import { TaskflowApiService } from '../../services/taskflow-api.service';

@Component({
  selector: 'app-projects-page',
  imports: [CommonModule, FormsModule],
  templateUrl: './projects.page.html',
  styleUrl: './projects.page.css'
})
export class ProjectsPage implements OnInit {
  private readonly api = inject(TaskflowApiService);

  projects: Project[] = [];
  loading = false;
  saving = false;
  error = '';
  success = '';

  editingId: number | null = null;
  form: ProjectRequest = this.emptyForm();

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.api.getProjects().subscribe({
      next: (projects) => {
        this.projects = projects;
        this.loading = false;
      },
      error: (err) => {
        this.error = this.toErrorMessage(err, 'Failed to load projects.');
        this.loading = false;
      }
    });
  }

  submit(): void {
    this.error = '';
    this.success = '';

    const payload: ProjectRequest = {
      name: this.form.name.trim(),
      description: this.form.description?.trim() || null
    };

    if (!payload.name) {
      this.error = 'Project name is required.';
      return;
    }

    this.saving = true;
    const request$ = this.editingId == null
      ? this.api.createProject(payload)
      : this.api.updateProject(this.editingId, payload);

    request$.subscribe({
      next: () => {
        this.success = this.editingId == null ? 'Project created.' : 'Project updated.';
        this.saving = false;
        this.resetForm();
        this.load();
      },
      error: (err) => {
        this.error = this.toErrorMessage(err, 'Failed to save project.');
        this.saving = false;
      }
    });
  }

  edit(project: Project): void {
    this.editingId = project.id;
    this.form = {
      name: project.name,
      description: project.description ?? ''
    };
    this.error = '';
    this.success = '';
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cancelEdit(): void {
    this.resetForm();
    this.error = '';
    this.success = '';
  }

  remove(project: Project): void {
    const confirmed = window.confirm(`Delete project "${project.name}"? Its tasks will also be removed.`);
    if (!confirmed) return;

    this.error = '';
    this.success = '';
    this.api.deleteProject(project.id).subscribe({
      next: () => {
        this.success = 'Project deleted.';
        if (this.editingId === project.id) {
          this.resetForm();
        }
        this.load();
      },
      error: (err) => {
        this.error = this.toErrorMessage(err, 'Failed to delete project.');
      }
    });
  }

  trackById(_: number, project: Project): number {
    return project.id;
  }

  private resetForm(): void {
    this.editingId = null;
    this.form = this.emptyForm();
  }

  private emptyForm(): ProjectRequest {
    return { name: '', description: '' };
  }

  private toErrorMessage(err: unknown, fallback: string): string {
    const anyErr = err as { error?: { message?: string }; message?: string; status?: number };
    if (anyErr?.error?.message) return anyErr.error.message;
    if (anyErr?.status === 0) return 'Cannot reach backend API. Check that the backend is running.';
    if (anyErr?.message) return anyErr.message;
    return fallback;
  }
}
