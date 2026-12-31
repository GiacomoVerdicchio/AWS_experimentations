import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  DashboardResponse,
  Project,
  ProjectRequest,
  Task,
  TaskPriority,
  TaskRequest,
  TaskStatus
} from '../models/api.models';

export interface TaskFilters {
  projectId?: number | null;
  status?: TaskStatus | '';
  priority?: TaskPriority | '';
  dueBefore?: string;
  dueAfter?: string;
}

@Injectable({ providedIn: 'root' })
export class TaskflowApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiBaseUrl;

  // Dashboard
  getDashboard(): Observable<DashboardResponse> {
    return this.http.get<DashboardResponse>(`${this.baseUrl}/api/dashboard`);
  }

  // Projects
  getProjects(): Observable<Project[]> {
    return this.http.get<Project[]>(`${this.baseUrl}/api/projects`);
  }

  getProject(id: number): Observable<Project> {
    return this.http.get<Project>(`${this.baseUrl}/api/projects/${id}`);
  }

  createProject(payload: ProjectRequest): Observable<Project> {
    return this.http.post<Project>(`${this.baseUrl}/api/projects`, payload);
  }

  updateProject(id: number, payload: ProjectRequest): Observable<Project> {
    return this.http.put<Project>(`${this.baseUrl}/api/projects/${id}`, payload);
  }

  deleteProject(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/api/projects/${id}`);
  }

  // Tasks
  getTasks(filters?: TaskFilters): Observable<Task[]> {
    let params = new HttpParams();
    if (filters) {
      if (filters.projectId != null && filters.projectId !== undefined && (filters.projectId as any) !== '') {
        params = params.set('projectId', String(filters.projectId));
      }
      if (filters.status) params = params.set('status', filters.status);
      if (filters.priority) params = params.set('priority', filters.priority);
      if (filters.dueBefore) params = params.set('dueBefore', filters.dueBefore);
      if (filters.dueAfter) params = params.set('dueAfter', filters.dueAfter);
    }
    return this.http.get<Task[]>(`${this.baseUrl}/api/tasks`, { params });
  }

  getTask(id: number): Observable<Task> {
    return this.http.get<Task>(`${this.baseUrl}/api/tasks/${id}`);
  }

  createTask(payload: TaskRequest): Observable<Task> {
    return this.http.post<Task>(`${this.baseUrl}/api/tasks`, payload);
  }

  updateTask(id: number, payload: TaskRequest): Observable<Task> {
    return this.http.put<Task>(`${this.baseUrl}/api/tasks/${id}`, payload);
  }

  deleteTask(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/api/tasks/${id}`);
  }
}
