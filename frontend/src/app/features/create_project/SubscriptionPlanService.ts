import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../enviroments/enviroment';
import { SubscriptionPlan } from '../../models/subscription-plan';

export type PlanInput = Omit<SubscriptionPlan, 'apiId' | 'id'>;

@Injectable({ providedIn: 'root' })
export class SubscriptionPlanService {
  private readonly http = inject(HttpClient);

  private url(projectId: number): string {
    return `${environment.apiBaseUrl}/projects/${projectId}/plans`;
  }

  list(projectId: number) {
    return this.http.get<SubscriptionPlan[]>(this.url(projectId));
  }

  create(projectId: number, plan: PlanInput) {
    return this.http.post<SubscriptionPlan>(this.url(projectId), plan);
  }

  update(projectId: number, id: number, plan: PlanInput) {
    return this.http.put<SubscriptionPlan>(`${this.url(projectId)}/${id}`, plan);
  }

  setStatus(projectId: number, id: number, isActive: boolean) {
    return this.http.patch<SubscriptionPlan>(`${this.url(projectId)}/${id}/status`, { isActive });
  }
}
