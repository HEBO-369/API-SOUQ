import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { environment } from '../../../../enviroments/enviroment';
import { ProjectStore } from '../ProjectStore';
import { PlansList } from './plans.list';

describe('PlansList', () => {
  const project = { id: 42, title: 'Weather', slug: 'weather', state: 'DRAFT' };
  const plan = { id: 5, apiId: 42, name: 'Starter', price: 8, durationDays: 30, requestLimit: 20,
    rateLimitPerMinute: null, isActive: false };
  const url = environment.apiBaseUrl + '/projects/42/plans';

  function setup(state = 'DRAFT') {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    const http = TestBed.inject(HttpTestingController);
    const store = TestBed.inject(ProjectStore);
    store.set({ ...project, state });
    const fixture = TestBed.createComponent(PlansList);
    fixture.detectChanges();
    return { fixture, http, page: fixture.componentInstance, root: fixture.nativeElement, store };
  }

  afterEach(() => TestBed.inject(HttpTestingController).verify());

  it('loads, retries and creates without reloading', () => {
    const { fixture, http, page, root } = setup();
    expect(root.textContent).toContain('Loading plans');
    http.expectOne(url).flush('Offline', { status: 500, statusText: 'Error' });
    fixture.detectChanges();
    expect(root.textContent).toContain('Offline');
    root.querySelector('button').click();
    fixture.detectChanges();
    http.expectOne(url).flush([]);
    fixture.detectChanges();
    expect(root.textContent).toContain('No plans yet');
    root.querySelector('button').click();
    fixture.detectChanges();
    expect(root.querySelector('dialog')).toBeTruthy();
    page.save(plan);
    http.expectOne({ url, method: 'POST' }).flush(plan);
    fixture.detectChanges();
    expect(root.querySelector('dialog')).toBeNull();
    expect(root.textContent).toContain('Starter created');
    expect(root.textContent).toContain('Inactive');
  });

  it('keeps validation feedback in the modal and applies edit and status responses', () => {
    const { fixture, http, page, root } = setup();
    http.expectOne(url).flush([plan]);
    page.open(plan);
    page.save(plan);
    http.expectOne(url + '/5').flush({ fieldErrors: { price: 'too low' } }, { status: 400, statusText: 'Invalid' });
    fixture.detectChanges();
    expect(root.querySelector('dialog').textContent).toContain('price too low');
    page.save(plan);
    http.expectOne(url + '/5').flush({ ...plan, name: 'New' });
    page.toggle(page.plans()[0]);
    http.expectOne(url + '/5/status').flush({ ...plan, name: 'New', isActive: true });
    fixture.detectChanges();
    expect(root.textContent).toContain('New activated');
    expect(root.textContent).toContain('Deactivate');
  });

  it('shows inactive plans read-only during review and handles switching projects', () => {
    const { http, root, fixture, store } = setup('PENDING_REVIEW');
    http.expectOne(url).flush([plan]);
    fixture.detectChanges();
    expect(root.textContent).toContain('Inactive');
    expect(root.querySelector('button')).toBeNull();
    store.set({ ...project, id: 7 });
    fixture.detectChanges();
    http.expectOne(environment.apiBaseUrl + '/projects/7/plans').flush([]);
    fixture.detectChanges();
    expect(root.textContent).not.toContain('Starter');
  });
});
