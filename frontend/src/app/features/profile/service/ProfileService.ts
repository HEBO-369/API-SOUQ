import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { User } from '../model/user';
import { environment } from '../../../../enviroments/enviroment';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  // Change to your backend URL (better: put it in environment.ts)
  // private readonly baseUrl = 'http://localhost:8080';
private readonly baseUrl = environment.apiBaseUrl;
  constructor(private http: HttpClient) {}

  getUser(id: number): Observable<User> {
    const params = new HttpParams().set('id', id);
    return this.http.get<User>(`${this.baseUrl}/getUser`, { params });
  }

  // Backend returns a plain String, so responseType must be 'text'
  updateEmail(id: number, newEmail: string): Observable<string> {
    const params = new HttpParams().set('id', id).set('newEmail', newEmail);
    return this.http.post(`${this.baseUrl}/updateEmail`, null, { params, responseType: 'text' });
  }

  updateFirstName(id: number, name: string): Observable<string> {
    const params = new HttpParams().set('id', id).set('name', name);
    return this.http.post(`${this.baseUrl}/updateFirstName`, null, { params, responseType: 'text' });
  }

  updateLastName(id: number, name: string): Observable<string> {
    const params = new HttpParams().set('id', id).set('name', name);
    return this.http.post(`${this.baseUrl}/updateLastName`, null, { params, responseType: 'text' });
  }

  // Backend returns Boolean (JSON true/false)
  updatePassword(id: number, oldPassword: string, newPassword: string): Observable<boolean> {
    const params = new HttpParams()
      .set('id', id)
      .set('oldPassword', oldPassword)
      .set('newPassword', newPassword);
    return this.http.post<boolean>(`${this.baseUrl}/updatePassword`, null, { params });
  }
}