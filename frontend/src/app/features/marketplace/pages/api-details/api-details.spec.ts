import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { of, throwError } from 'rxjs';
import { ApiDetailsPage } from './api-details';
import { MarketplaceService } from '../../service/marketplace.service';
import { ApiDetails } from '../../model/api-details.model';

describe('ApiDetailsPage', () => {
  let fixture: ComponentFixture<ApiDetailsPage>;
  let component: ApiDetailsPage;
  let marketplaceServiceSpy: jasmine.SpyObj<MarketplaceService>;

  const mockApi: ApiDetails = {
    id: 1,
    title: 'Egypt Weather API',
    description: 'Weather forecasts',
    hostingType: 'HOSTED',
    slug: 'egypt-weather-api',
    status: 'PUBLIC',
    thumbnailUrl: null,
    createdAt: '2026-11-19T12:00:00',
    updatedAt: '2026-11-19T12:00:00',
    seller: { id: 1, name: 'Alice Johnson' },
    categories: ['Weather'],
    languages: ['Java'],
    frameworks: ['Spring Boot'],
    endpoints: [{ id: 1, httpMethod: 'GET', path: '/v1/forecast', ioSchema: null, dummyInputData: null }],
    plans: [{ id: 1, name: 'Free', price: 0, requestLimit: 1000, rateLimitPerMinute: 10, durationDays: 30 }],
    media: [],
  };

  function setup(param: string) {
    marketplaceServiceSpy = jasmine.createSpyObj('MarketplaceService', [
      'getApiDetailsById',
      'getApiDetailsBySlug',
    ]);

    TestBed.configureTestingModule({
      imports: [ApiDetailsPage],
      providers: [
        { provide: MarketplaceService, useValue: marketplaceServiceSpy },
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: convertToParamMap({ idOrSlug: param }) } } },
      ],
    });
  }

  it('should load and display API details by slug', () => {
    setup('egypt-weather-api');
    marketplaceServiceSpy.getApiDetailsBySlug.and.returnValue(of(mockApi));

    fixture = TestBed.createComponent(ApiDetailsPage);
    component = fixture.componentInstance;
    fixture.detectChanges();

    const text = fixture.nativeElement.textContent;
    expect(component.loading).toBeFalse();
    expect(text).toContain('Egypt Weather API');
    expect(text).toContain('Alice Johnson');
  });

  it('should show not found message on 404', () => {
    setup('9999');
    marketplaceServiceSpy.getApiDetailsById.and.returnValue(throwError(() => ({ status: 404 })));

    fixture = TestBed.createComponent(ApiDetailsPage);
    component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component.errorMessage).toBe('API project not found.');
  });
});