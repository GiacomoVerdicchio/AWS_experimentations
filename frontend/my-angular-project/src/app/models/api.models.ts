export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'DONE';
export type TaskPriority = 'LOW' | 'MEDIUM' | 'HIGH';

export interface Project {
  id: number;
  name: string;
  description?: string | null;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProjectRequest {
  name: string;
  description?: string | null;
}

export interface Task {
  id: number;
  projectId: number;
  projectName?: string;
  title: string;
  description?: string | null;
  status: TaskStatus;
  priority: TaskPriority;
  dueDate?: string | null;
  createdAt?: string;
  updatedAt?: string;
}

export interface TaskRequest {
  projectId: number;
  title: string;
  description?: string | null;
  status: TaskStatus;
  priority: TaskPriority;
  dueDate?: string | null;
}

export interface StatusCount {
  status: string;
  count: number;
}

export interface DashboardResponse {
  projectCount: number;
  taskCount: number;
  completedTasks: number;
  inProgressTasks: number;
  tasksByStatus: StatusCount[];
}
