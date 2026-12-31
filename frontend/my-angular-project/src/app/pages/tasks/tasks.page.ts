import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { Project, Task, TaskPriority, TaskRequest, TaskStatus } from '../../models/api.models';
import { TaskFilters, TaskflowApiService } from '../../services/taskflow-api.service';

type StatusFilter = TaskStatus | '';
type PriorityFilter = TaskPriority | '';

@Component({
  selector: 'app-tasks-page',
  imports: [CommonModule, FormsModule],
  templateUrl: './tasks.page.html',
  styleUrl: './tasks.page.css'
})
export class TasksPage implements OnInit {
  private readonly api = inject(TaskflowApiService);
  private readonly route = inject(ActivatedRoute);

  projects: Project[] = [];
  tasks: Task[] = [];

  loading = false;
  saving = false;
  error = '';
  success = '';

  editingId: number | null = null;

  filters: {
    projectId: string;
    status: StatusFilter;
    priority: PriorityFilter;
    dueBefore: string;
    dueAfter: string;
  } = {
    projectId: '',
    status: '',
    priority: '',
    dueBefore: '',
    dueAfter: ''
  };

  form: {
    projectId: string;
    title: string;
    description: string;
    status: TaskStatus;
    priority: TaskPriority;
    dueDate: string;
  } = this.emptyForm();

  readonly statuses: TaskStatus[] = ['TODO', 'IN_PROGRESS', 'DONE'];
  readonly priorities: TaskPriority[] = ['LOW', 'MEDIUM', 'HIGH'];

  ngOnInit(): void {
    const projectIdParam = this.route.snapshot.queryParamMap.get('projectId');
    if (projectIdParam) {
      this.filters.projectId = projectIdParam;
      this.form.projectId = projectIdParam;
    }

    this.loadProjects();
    this.loadTasks();
  }

  loadProjects(): void {
    this.api.getProjects().subscribe({
      next: (projects) => {
        this.projects = projects;
        // If there is only one project and form has no selection, preselect it for convenience.
        if (!this.form.projectId && projects.length === 1) {
          this.form.projectId = String(projects[0].id);
        }
      },
      error: (err) => {
        this.error = this.toErrorMessage(err, 'Failed to load projects.');
      }
    });
  }

  loadTasks(): void {
    this.loading = true;
    this.error = '';
    this.api.getTasks(this.buildFilters()).subscribe({
      next: (tasks) => {
        this.tasks = tasks;
        this.loading = false;
      },
      error: (err) => {
        this.error = this.toErrorMessage(err, 'Failed to load tasks.');
        this.loading = false;
      }
    });
  }

  applyFilters(): void {
    this.loadTasks();
  }

  clearFilters(): void {
    this.filters = {
      projectId: '',
      status: '',
      priority: '',
      dueBefore: '',
      dueAfter: ''
    };
    this.loadTasks();
  }

  submit(): void {
    this.error = '';
    this.success = '';

    const payload = this.buildPayload();
    if (!payload) return;

    this.saving = true;
    const request$ = this.editingId == null
      ? this.api.createTask(payload)
      : this.api.updateTask(this.editingId, payload);

    request$.subscribe({
      next: () => {
        this.success = this.editingId == null ? 'Task created.' : 'Task updated.';
        this.saving = false;
        const keepProjectId = this.form.projectId;
        this.resetForm();
        this.form.projectId = keepProjectId;
        this.loadTasks();
      },
      error: (err) => {
        this.error = this.toErrorMessage(err, 'Failed to save task.');
        this.saving = false;
      }
    });
  }

  edit(task: Task): void {
    this.editingId = task.id;
    this.form = {
      projectId: String(task.projectId),
      title: task.title,
      description: task.description ?? '',
      status: task.status,
      priority: task.priority,
      dueDate: task.dueDate ?? ''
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

  remove(task: Task): void {
    const confirmed = window.confirm(`Delete task "${task.title}"?`);
    if (!confirmed) return;

    this.error = '';
    this.success = '';
    this.api.deleteTask(task.id).subscribe({
      next: () => {
        this.success = 'Task deleted.';
        if (this.editingId === task.id) {
          this.resetForm();
        }
        this.loadTasks();
      },
      error: (err) => {
        this.error = this.toErrorMessage(err, 'Failed to delete task.');
      }
    });
  }

  trackById(_: number, task: Task): number {
    return task.id;
  }

  statusLabel(status: TaskStatus): string {
    switch (status) {
      case 'TODO': return 'To do';
      case 'IN_PROGRESS': return 'In progress';
      case 'DONE': return 'Done';
      default: return status;
    }
  }

  priorityLabel(priority: TaskPriority): string {
    switch (priority) {
      case 'LOW': return 'Low';
      case 'MEDIUM': return 'Medium';
      case 'HIGH': return 'High';
      default: return priority;
    }
  }

  projectName(projectId: number): string {
    return this.projects.find((p) => p.id === projectId)?.name ?? `Project #${projectId}`;
  }

  private buildFilters(): TaskFilters {
    return {
      projectId: this.filters.projectId ? Number(this.filters.projectId) : undefined,
      status: this.filters.status || undefined,
      priority: this.filters.priority || undefined,
      dueBefore: this.filters.dueBefore || undefined,
      dueAfter: this.filters.dueAfter || undefined
    };
  }

  private buildPayload(): TaskRequest | null {
    if (!this.form.projectId) {
      this.error = 'Project is required.';
      return null;
    }
    const title = this.form.title.trim();
    if (!title) {
      this.error = 'Task title is required.';
      return null;
    }

    return {
      projectId: Number(this.form.projectId),
      title,
      description: this.form.description.trim() || null,
      status: this.form.status,
      priority: this.form.priority,
      dueDate: this.form.dueDate || null
    };
  }

  private resetForm(): void {
    const currentProject = this.form.projectId;
    this.editingId = null;
    this.form = this.emptyForm();
    this.form.projectId = currentProject;
  }

  private emptyForm() {
    return {
      projectId: '',
      title: '',
      description: '',
      status: 'TODO' as TaskStatus,
      priority: 'MEDIUM' as TaskPriority,
      dueDate: ''
    };
  }

  private toErrorMessage(err: unknown, fallback: string): string {
    const anyErr = err as { error?: { message?: string }; message?: string; status?: number };
    if (anyErr?.error?.message) return anyErr.error.message;
    if (anyErr?.status === 0) return 'Cannot reach backend API. Check that the backend is running.';
    if (anyErr?.message) return anyErr.message;
    return fallback;
  }
}
