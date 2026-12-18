import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../enviroments/enviroment';
import { SubscriptionPlanDto, UpsertPlanRequest } from './plan.model';

@Injectable({ providedIn: 'root' })
export class Plan {
  private readonly http = inject(HttpClient);
  // environment.apiBaseUrl already ends with /api
  private readonly baseUrl = `${environment.apiBaseUrl}/projects`;

  getPlansByProject(projectId: number): Observable<SubscriptionPlanDto[]> {
    return this.http.get<SubscriptionPlanDto[]>(`${this.baseUrl}/${projectId}/plans`);
  }

  createPlan(projectId: number, body: UpsertPlanRequest): Observable<SubscriptionPlanDto> {
    return this.http.post<SubscriptionPlanDto>(`${this.baseUrl}/${projectId}/plans`, body);
  }

  updatePlan(
    projectId: number,
    planId: number,
    body: UpsertPlanRequest,
  ): Observable<SubscriptionPlanDto> {
    return this.http.put<SubscriptionPlanDto>(
      `${this.baseUrl}/${projectId}/plans/${planId}`,
      body,
    );
  }

  togglePlanStatus(
    projectId: number,
    planId: number,
    active: boolean,
  ): Observable<SubscriptionPlanDto> {
    const action = active ? 'activate' : 'deactivate';
    return this.http.patch<SubscriptionPlanDto>(
      `${this.baseUrl}/${projectId}/plans/${planId}/${action}`,
      null,
    );
  }
}