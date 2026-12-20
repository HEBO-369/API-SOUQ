import { TestBed } from '@angular/core/testing';
import { EndpointPlaygroundComponent } from './endpoint-playground';

function create(endpoint: Record<string, unknown>) {
  TestBed.configureTestingModule({ imports: [EndpointPlaygroundComponent] });
  const fixture = TestBed.createComponent(EndpointPlaygroundComponent);
  fixture.componentRef.setInput('apiSlug', 'weather-forecast-api');
  fixture.componentRef.setInput('endpoint', endpoint);
  fixture.detectChanges();
  return fixture;
}

describe('EndpointPlaygroundComponent', () => {
  it('pre-populates params from dummyInputData and builds a cURL snippet with a query string', () => {
    const fixture = create({
      id: 1,
      name: 'Current weather',
      description: null,
      httpMethod: 'GET',
      path: '/weather/current',
      ioSchema: { queryParams: [{ name: 'city', type: 'string' }] },
      dummyInputData: { queryParams: { city: 'Alexandria' } },
      dummyOutputData: null,
    });

    expect(fixture.componentInstance.queryValues()['city']).toBe('Alexandria');
    expect(fixture.componentInstance.codeSnippet()).toContain('curl -X GET');
    expect(fixture.componentInstance.codeSnippet()).toContain('city=Alexandria');
  });

  it('substitutes path parameters instead of leaving the placeholder literal', () => {
    const fixture = create({
      id: 2,
      name: 'Weather by city',
      description: null,
      httpMethod: 'GET',
      path: '/weather/{city}/now',
      ioSchema: { pathParams: [{ name: 'city', type: 'string' }] },
      dummyInputData: { pathParams: { city: 'Cairo' } },
      dummyOutputData: null,
    });

    expect(fixture.componentInstance.resolvedPath()).toBe('/weather/Cairo/now');
    expect(fixture.componentInstance.requestUrl()).not.toContain('{city}');
    expect(fixture.componentInstance.requestUrl()).not.toContain('city=Cairo');

    const root = fixture.nativeElement;
    const city = root.querySelector('#path-city');
    city.value = 'Alexandria';
    city.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(root.querySelector('.code-box').textContent).toContain('/weather/Alexandria/now');
    root.querySelector('[aria-label="Hide preview"]').click();
    fixture.detectChanges();
    expect(root.querySelector('.code-box')).toBeNull();
    root.querySelector('[aria-label="Show preview"]').click();
    fixture.detectChanges();
    expect(root.querySelector('.code-box').textContent).toContain('/weather/Alexandria/now');
  });
});
