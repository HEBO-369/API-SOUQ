import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { MarketPlace } from './market-place';

describe('MarketPlace', () => {
  it('displays results and lets users apply and clear hosting filters', () => {
    TestBed.configureTestingModule({
      imports: [MarketPlace],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(MarketPlace);
    const root = fixture.nativeElement;
    const http = TestBed.inject(HttpTestingController);
    const search = () => http.expectOne(req => req.url.endsWith('/v1/projects'));
    fixture.detectChanges();
    http.expectOne(req => req.url.endsWith('/v1/projects/filters'))
      .flush({ categories: [], languages: [], frameworks: [] });
    const results = { content: [{ id: 1, title: 'Weather' }], totalElements: 1, totalPages: 1 };
    search().flush(results);
    fixture.detectChanges();
    expect(root.querySelector('app-api-card').textContent).toContain('Weather');

    root.querySelector('.seg button:nth-child(2)').click();
    const filtered = search();
    expect(filtered.request.params.get('hostingType')).toBe('HOSTED');
    filtered.flush({ content: [], totalElements: 0, totalPages: 0 });
    fixture.detectChanges();
    expect(root.textContent).toContain('No APIs match your search');

    root.querySelector('.state button').click();
    const cleared = search();
    expect(cleared.request.params.has('hostingType')).toBeFalse();
    cleared.flush(results);
    fixture.detectChanges();
    expect(root.querySelector('app-api-card').textContent).toContain('Weather');
    http.verify();
  });
});
