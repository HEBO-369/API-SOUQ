import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { environment } from '../../../enviroments/enviroment';
import { SubscriptionPlanService } from './SubscriptionPlanService';

describe('SubscriptionPlanService', () => {
  it('scopes every operation to the specified project', () => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const http = TestBed.inject(HttpTestingController);
    const service = TestBed.inject(SubscriptionPlanService);
    const url = environment.apiBaseUrl + '/projects/42/plans';
    const body = { name: 'Basic', price: 5, requestLimit: null, rateLimitPerMinute: 20,
      durationDays: 30, isActive: false };
    service.list(42).subscribe();
    http.expectOne({ url, method: 'GET' }).flush([]);
    service.create(42, body).subscribe();
    expect(http.expectOne({ url, method: 'POST' }).request.body).toEqual(body);
    service.update(42, 9, body).subscribe();
    expect(http.expectOne({ url: url + '/9', method: 'PUT' }).request.body).toEqual(body);
    service.setStatus(42, 9, true).subscribe();
    expect(http.expectOne({ url: url + '/9/status', method: 'PATCH' }).request.body).toEqual({ isActive: true });
    http.verify();
  });
});
