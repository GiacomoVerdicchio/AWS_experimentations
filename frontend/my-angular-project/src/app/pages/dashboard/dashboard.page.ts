import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DashboardResponse } from '../../models/api.models';
import { TaskflowApiService } from '../../services/taskflow-api.service';

@Component({
  selector: 'app-dashboard-page',
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.page.html',
  styleUrl: './dashboard.page.css'
})
export class DashboardPage implements OnInit {
  private readonly api = inject(TaskflowApiService);

  dashboard: DashboardResponse | null = null;
  loading = false;
  error = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.api.getDashboard().subscribe({
      next: (data) => {
        this.dashboard = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = this.toErrorMessage(err, 'Failed to load dashboard.');
        this.loading = false;
      }
    });
  }

  statusLabel(status: string): string {
    switch (status) {
      case 'TODO':
        return 'To do';
      case 'IN_PROGRESS':
        return 'In progress';
      case 'DONE':
        return 'Done';
      default:
        return status;
    }
  }

  statusCount(status: string): number {
    return this.dashboard?.tasksByStatus?.find((s) => s.status === status)?.count ?? 0;
  }

  private toErrorMessage(err: unknown, fallback: string): string {
    const anyErr = err as { error?: { message?: string }; message?: string; status?: number };
    if (anyErr?.error?.message) return anyErr.error.message;
    if (anyErr?.message) return anyErr.message;
    if (anyErr?.status === 0) return 'Cannot reach backend API. Check that the backend is running.';
    return fallback;
  }
}
