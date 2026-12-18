import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../../enviroments/enviroment';
import { ProjectStore } from '../ProjectStore';
import { ProjectSettings } from './project.settings';

describe('ProjectSettings', () => {
  const url = environment.apiBaseUrl + '/projects/42/publish';
  const draft = { id: 42, title: 'Weather', slug: 'weather', state: 'DRAFT' };

  function setup(state = 'DRAFT') {
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()] });
    const http = TestBed.inject(HttpTestingController);
    const store = TestBed.inject(ProjectStore);
    store.set({ ...draft, state });
    const fixture = TestBed.createComponent(ProjectSettings);
    fixture.detectChanges();
    return { fixture, http, store, page: fixture.componentInstance, root: fixture.nativeElement };
  }

  afterEach(() => TestBed.inject(HttpTestingController).verify());

  it('asks once, blocks duplicate requests and updates the shared state after approval is requested', () => {
    const { fixture, http, root, store, page } = setup();
    root.querySelector('button').click();
    fixture.detectChanges();
    http.expectNone(url);
    root.querySelector('.confirm .btn:not(.secondary)').click();
    page.submit();
    fixture.detectChanges();
    expect(root.querySelector('.confirm button').disabled).toBeTrue();
    http.expectOne({ url, method: 'POST' }).flush({ ...draft, state: 'PENDING_REVIEW', status: 'PENDING_REVIEW' });
    fixture.detectChanges();
    expect(store.project()?.state).toBe('PENDING_REVIEW');
    expect(root.textContent).toContain('submitted for administrator review');
    expect(root.querySelector('button')).toBeNull();
  });

  it('shows all publishing errors and keeps the draft editable', () => {
    const { fixture, page, http, root, store } = setup();
    page.confirming.set(true);
    page.submit();
    http.expectOne(url).flush([{ message: 'Missing 200' }, { message: 'No active plan' }],
      { status: 400, statusText: 'Invalid' });
    fixture.detectChanges();
    expect(root.querySelectorAll('[role=alert] li').length).toBe(2);
    expect(root.textContent).toContain('Missing 200');
    expect(root.textContent).toContain('No active plan');
    expect(store.project()?.state).toBe('DRAFT');
    expect(root.querySelector('button').textContent).toContain('Publish');
  });

  for (const state of ['PENDING_REVIEW', 'REJECTED', 'ARCHIVED', 'PUBLISHED']) {
    it('prevents submission for ' + state, () => {
      const { page, root, http } = setup(state);
      expect(root.querySelector('button')).toBeNull();
      page.confirming.set(true);
      page.submit();
      http.expectNone(url);
    });
  }
});
