import { TestBed } from '@angular/core/testing';
import { EndpointsSidebarComponent } from './endpoints-sidebar';

describe('EndpointsSidebarComponent', () => {
  it('filters endpoints by search query', () => {
    TestBed.configureTestingModule({ imports: [EndpointsSidebarComponent] });
    const fixture = TestBed.createComponent(EndpointsSidebarComponent);
    fixture.componentRef.setInput('endpoints', [
      { id: 1, httpMethod: 'GET', path: '/weather/current', ioSchema: null, dummyInputData: null },
      { id: 2, httpMethod: 'POST', path: '/sentiment/analyze', ioSchema: null, dummyInputData: null },
    ]);
    fixture.detectChanges();

    fixture.componentInstance.query.set('sentiment');
    expect(fixture.componentInstance.filtered().length).toBe(1);
    expect(fixture.componentInstance.filtered()[0].path).toBe('/sentiment/analyze');
  });
});