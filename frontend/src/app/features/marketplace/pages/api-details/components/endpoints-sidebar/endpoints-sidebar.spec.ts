import { TestBed } from '@angular/core/testing';
import { EndpointsSidebarComponent } from './endpoints-sidebar';

describe('EndpointsSidebarComponent', () => {
  it('filters endpoints by search query across name, method and path', () => {
    TestBed.configureTestingModule({ imports: [EndpointsSidebarComponent] });
    const fixture = TestBed.createComponent(EndpointsSidebarComponent);
    fixture.componentRef.setInput('endpoints', [
      { id: 1, name: 'Current weather', description: null, httpMethod: 'GET', path: '/weather/current', ioSchema: null, dummyInputData: null, dummyOutputData: null },
      { id: 2, name: 'Analyze sentiment', description: null, httpMethod: 'POST', path: '/sentiment/analyze', ioSchema: null, dummyInputData: null, dummyOutputData: null },
    ]);
    fixture.detectChanges();

    fixture.componentInstance.query.set('sentiment');
    expect(fixture.componentInstance.filtered().length).toBe(1);
    expect(fixture.componentInstance.filtered()[0].path).toBe('/sentiment/analyze');

    fixture.componentInstance.query.set('current weather');
    expect(fixture.componentInstance.filtered().length).toBe(1);
    expect(fixture.componentInstance.filtered()[0].id).toBe(1);
  });
});
