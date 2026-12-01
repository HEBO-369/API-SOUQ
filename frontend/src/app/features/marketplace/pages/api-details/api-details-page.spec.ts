import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { ApiDetailsPage } from './api-details-page';

describe('ApiDetailsPage', () => {
  it('renders API title and switches to 404 state on missing project', () => {
    TestBed.configureTestingModule({
      imports: [ApiDetailsPage],
      providers: [
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: ActivatedRoute, useValue: { paramMap: of(convertToParamMap({ apiId: '999' })) } },
      ],
    });

    const fixture = TestBed.createComponent(ApiDetailsPage);
    const httpMock = TestBed.inject(HttpTestingController);
    fixture.detectChanges();

    const req = httpMock.expectOne(r => r.url.endsWith('/v1/projects/999'));
    req.flush({ message: 'Not Found' }, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();

    expect(fixture.componentInstance.notFound()).toBeTrue();
    expect(fixture.nativeElement.textContent).toContain('API Project Not Found');
    httpMock.verify();
  });
});