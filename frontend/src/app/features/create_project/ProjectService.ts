import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../enviroments/enviroment'; // adjust if your folder differs
import { Project, InitialProjectRequest, ProjectTag } from './model';

@Injectable({ providedIn: 'root' })
export class ProjectService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/projects`;

  getMyProjects(): Observable<Project[]> {
    return this.http.get<Project[]>(`${this.baseUrl}/getAllProjectsOfProvider`);
  }

  initializeProject(body: InitialProjectRequest): Observable<Project> {
    return this.http.post<Project>(`${this.baseUrl}/initialize`, body);
  }

  updateProject(project: Project): Observable<Project> {
    return this.http.put<Project>(this.baseUrl, project);
  }

  publish(projectId: number): Observable<Project> {
    return this.http.post<Project>(`${this.baseUrl}/${projectId}/publish`, {});
  }

  // ---- catalogs (everything the user can pick from) ----
  getCategories(): Observable<ProjectTag[]> {
    return this.http.get<ProjectTag[]>(`${this.baseUrl}/categories`);
  }
  getFrameworks(): Observable<ProjectTag[]> {
    return this.http.get<ProjectTag[]>(`${this.baseUrl}/frameworks`);
  }
  getLanguages(): Observable<ProjectTag[]> {
    return this.http.get<ProjectTag[]>(`${this.baseUrl}/programming-languages`);
  }

  // ---- attach to a project ----
  addCategory(tag: ProjectTag): Observable<ProjectTag> {
    return this.http.post<ProjectTag>(`${this.baseUrl}/categories`, tag);
  }
  addFramework(tag: ProjectTag): Observable<ProjectTag> {
    return this.http.post<ProjectTag>(`${this.baseUrl}/frameworks`, tag);
  }
  addLanguage(tag: ProjectTag): Observable<ProjectTag> {
    // NOTE: the backend POST path is /languages, but GET/DELETE use /programming-languages
    return this.http.post<ProjectTag>(`${this.baseUrl}/languages`, tag);
  }

  // ---- detach from a project (DELETE with a body) ----
  removeCategory(tag: ProjectTag): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/categories`, { body: tag });
  }
  removeFramework(tag: ProjectTag): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/frameworks`, { body: tag });
  }
  removeLanguage(tag: ProjectTag): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/programming-languages`, { body: tag });
  }
  regenerateGatewaySecret(projectId: number): Observable<{ gatewaySecret: string }> {
  return this.http.post<{ gatewaySecret: string }>(
    `${this.baseUrl}/gateway-secret/regenerate`, { projectId });
}
}