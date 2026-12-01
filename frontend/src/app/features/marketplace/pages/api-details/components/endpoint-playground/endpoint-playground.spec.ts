import { TestBed } from '@angular/core/testing';
import { EndpointPlaygroundComponent } from './endpoint-playground';

describe('EndpointPlaygroundComponent', () => {
  it('pre-populates params from dummyInputData and builds cURL snippet', () => {
    TestBed.configureTestingModule({ imports: [EndpointPlaygroundComponent] });
    const fixture = TestBed.createComponent(EndpointPlaygroundComponent);
    fixture.componentRef.setInput('apiSlug', 'weather-forecast-api');
    fixture.componentRef.setInput('endpoint', {
      id: 1,
      httpMethod: 'GET',
      path: '/weather/current',
      ioSchema: { input: { city: 'string' }, output: { temp_c: 'number' } },
      dummyInputData: { city: 'Alexandria' },
    });
    fixture.detectChanges();

    expect(fixture.componentInstance.paramValues()['city']).toBe('Alexandria');
    expect(fixture.componentInstance.codeSnippet()).toContain('curl -X GET');
    expect(fixture.componentInstance.codeSnippet()).toContain('city=Alexandria');
  });
});