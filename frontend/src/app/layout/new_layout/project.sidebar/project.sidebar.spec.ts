import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Auth } from '../../../core/services/auth';
import { ProjectSidebar } from './project.sidebar';

describe('ProjectSidebar', () => {
  it('keeps Plans and Settings scoped to the selected project', () => {
    TestBed.configureTestingModule({ providers: [provideRouter([]), { provide: Auth, useValue: {} }] });
    const fixture = TestBed.createComponent(ProjectSidebar);
    fixture.componentRef.setInput('open', true);
    for (const id of ['42', '79']) {
      fixture.componentRef.setInput('projectId', id);
      fixture.detectChanges();
      const nav = fixture.nativeElement;
      expect(nav.querySelector(`a[href="/projects/${id}/plans"]`).textContent).toBe('Plans');
      expect(nav.querySelector(`a[href="/projects/${id}/settings"]`).textContent).toBe('Settings');
    }
  });
});
