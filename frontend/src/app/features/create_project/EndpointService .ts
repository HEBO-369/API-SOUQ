import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../enviroments/enviroment'; // adjust if your folder differs
import { EndPointCard, NewEndPoint, EndpointDto } from './EndpointModel';

@Injectable({ providedIn: 'root' })
export class EndpointService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiBaseUrl}/endpoints`;

  getAllEndpointsOfProject(projectId: number): Observable<EndPointCard[]> {
    return this.http.get<EndPointCard[]>(`${this.baseUrl}/getAllEndpointsOfProject/${projectId}`);
  }

  initializeEndpoint(body: NewEndPoint): Observable<EndPointCard> {
    return this.http.post<EndPointCard>(`${this.baseUrl}/initialize`, body);
  }

  getCertainEndpoint(projectId: number, endpointId: number): Observable<EndpointDto> {
    return this.http.get<EndpointDto>(`${this.baseUrl}/getCertainEndPoint/${projectId}/${endpointId}`);
  }

  updateEndpoint(dto: EndpointDto): Observable<EndpointDto> {
    return this.http.put<EndpointDto>(`${this.baseUrl}/updateEndpoint`, dto);
  }

  deleteEndpoint(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/deleteEndpoint/${id}`);
  }
}