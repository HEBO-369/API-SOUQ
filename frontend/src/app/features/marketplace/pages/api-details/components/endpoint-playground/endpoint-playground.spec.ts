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
      ioSchema: { input: { city: 'string' }, output: { temp_c: 'number' } },
      dummyInputData: { city: 'Alexandria' },
      dummyOutputData: null,
    });

    expect(fixture.componentInstance.paramValues()['city']).toBe('Alexandria');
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
      ioSchema: { input: { city: 'string' } },
      dummyInputData: { city: 'Cairo' },
      dummyOutputData: null,
    });

    expect(fixture.componentInstance.resolvedPath()).toBe('/weather/Cairo/now');
    expect(fixture.componentInstance.requestUrl()).not.toContain('{city}');
    expect(fixture.componentInstance.requestUrl()).not.toContain('city=Cairo');
  });
});
