import { Routes } from '@angular/router';
import { DashboardPage } from './pages/dashboard/dashboard.page';
import { ProjectsPage } from './pages/projects/projects.page';
import { TasksPage } from './pages/tasks/tasks.page';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: 'dashboard', component: DashboardPage, title: 'TaskFlow - Dashboard' },
  { path: 'projects', component: ProjectsPage, title: 'TaskFlow - Projects' },
  { path: 'tasks', component: TasksPage, title: 'TaskFlow - Tasks' },
  { path: '**', redirectTo: 'dashboard' }
];
