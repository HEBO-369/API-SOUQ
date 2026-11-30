import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Admin } from '../model/Admin';
import { CreateAdminRequest } from '../model/CreateAdminRequest';
import { environment } from '../../../../enviroments/enviroment';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private http = inject(HttpClient);

  private readonly baseUrl = environment.apiBaseUrl.replace(/\/api$/, '');

  getAllAdmins(): Observable<Admin[]> {
    return this.http.get<Admin[]>(`${this.baseUrl}/retAllAdmins`);
  }

  createAdmin(body: CreateAdminRequest): Observable<Admin> {
    return this.http.post<Admin>(`${this.baseUrl}/createAdmin`, body);
  }

  deactivateAdmin(id: number): Observable<void> {
    const params = new HttpParams().set('id', id);
    return this.http.delete<void>(`${this.baseUrl}/deActiveAdmin`, { params });
  }
  activateAdmin(id: number): Observable<void> {
  const params = new HttpParams().set('id', id);
  return this.http.put<void>(`${this.baseUrl}/activeAdmin`, null, { params });
}
}
