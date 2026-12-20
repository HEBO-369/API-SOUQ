import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable,map} from 'rxjs';
import { User} from '../model/user';

import { environment } from '../../../../enviroments/enviroment';
import {ApiCardDto,ApiFilter,PageResponse} from '../../marketplace/pages/market-place/models/marketplace.models';
import { SubscriptionDetailsDTO } from '../model/SubscriptionDetailsDTO';
@Injectable({ providedIn: 'root' })
export class ProfileService {
  // Change to your backend URL (better: put it in environment.ts)
  // private readonly baseUrl = 'http://localhost:8080';
private readonly baseUrl = environment.apiBaseUrl;
  constructor(private http: HttpClient) {}

getSubscriptionDetails(
  subscriptionId: number
): Observable<SubscriptionDetailsDTO> {
  console.log(subscriptionId);
  return this.http.get<SubscriptionDetailsDTO>(
    `${this.baseUrl}/buyer/subscriptions/${subscriptionId}`
  );
}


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

  private buildFilterParams(filter:ApiFilter,page:number,size:number,sort:string):HttpParams {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', sort);

    Object.entries(filter).forEach(([key,value]) => {
      if(value === undefined || value === null || value === '') {
      }
      else if(Array.isArray(value)) {
        value.forEach((item) => {
          params = params.append(key, String(item));
        });
      }
      else{
       params =  params.set(key, String(value));
      }
    });
    return params;
  }

  private normalizePage<T>(raw: any): PageResponse<T> {
    const meta = raw?.page ?? raw;
    return {
      content: raw?.content ?? [],
      totalElements: meta?.totalElements ?? 0,
      totalPages: meta?.totalPages ?? 0,
      number: meta?.number ?? 0,
      size: meta?.size ?? 12,
    };
  }

  public getMyProjects(
    filter: ApiFilter = {},
    page = 0,
    size = 12,
    sort = 'createdAt,desc'
  ): Observable<PageResponse<ApiCardDto>> {
    const params = this.buildFilterParams(filter, page, size, sort);
    return this.http
      .get<any>(`${this.baseUrl}/v1/projects/mine`, { params })
      .pipe(map((res) => this.normalizePage<ApiCardDto>(res)));
  }

  public getSubscribedProjects(
    filter: ApiFilter = {},
    page = 0,
    size = 12,
    sort = 'createdAt,desc'
  ): Observable<PageResponse<ApiCardDto>> {
    const params = this.buildFilterParams(filter, page, size, sort);
    return this.http
      .get<any>(`${this.baseUrl}/v1/projects/subscribed`, { params })
      .pipe(map((res) => this.normalizePage<ApiCardDto>(res)));
  }
  
}
