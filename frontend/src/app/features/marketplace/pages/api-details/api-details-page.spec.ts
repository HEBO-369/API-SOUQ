import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, convertToParamMap, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { ApiDetailsPage } from './api-details-page';

const details = {
  id: 1,
  title: 'Weather Forecast API',
  slug: 'weather-forecast-api',
  description: 'Current weather',
  hostingType: 'HOSTED',
  status: 'ACTIVE',
  thumbnailUrl: null,
  startingPrice: 0,
  createdAt: null,
  updatedAt: null,
  seller: null,
  categories: [],
  languages: [],
  frameworks: [],
  analytics: null,
  endpoints: [],
  media: [],
  plans: [{ id: 7, name: 'Free', price: 0, requestLimit: 100, rateLimitPerMinute: 10, durationDays: 30 }],
};

function setup(apiId: string) {
  TestBed.configureTestingModule({
    imports: [ApiDetailsPage],
    providers: [
      provideRouter([]),
      provideHttpClient(),
      provideHttpClientTesting(),
      { provide: ActivatedRoute, useValue: { paramMap: of(convertToParamMap({ apiId })) } },
    ],
  });
  const fixture = TestBed.createComponent(ApiDetailsPage);
  const httpMock = TestBed.inject(HttpTestingController);
  fixture.detectChanges();
  return { fixture, httpMock };
}

describe('ApiDetailsPage', () => {
  it('renders the not-found state when the project does not exist', () => {
    const { fixture, httpMock } = setup('999');

    httpMock.expectOne(r => r.url.endsWith('/v1/projects/999'))
      .flush({ message: 'Not Found' }, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();

    expect(fixture.componentInstance.notFound()).toBeTrue();
    expect(fixture.nativeElement.textContent).toContain('API Project Not Found');
    httpMock.verify();
  });

  it('loads a project by slug and hands the chosen plan to checkout', () => {
    const { fixture, httpMock } = setup('weather-forecast-api');

    httpMock.expectOne(r => r.url.endsWith('/v1/projects/slug/weather-forecast-api')).flush(details);
    fixture.detectChanges();

    expect(fixture.componentInstance.api()?.title).toBe('Weather Forecast API');

    const router = TestBed.inject(Router);
    const navigate = spyOn(router, 'navigate');
    fixture.componentInstance.onSubscribe(fixture.componentInstance.api()!.plans[0]);

    expect(navigate).toHaveBeenCalledWith(['/checkout', 7]);
    httpMock.verify();
  });
});
