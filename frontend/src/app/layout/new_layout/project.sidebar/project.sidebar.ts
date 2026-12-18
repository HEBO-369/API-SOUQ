import { Component, computed, inject, input } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { Auth } from '../../../core/services/auth';

@Component({
  selector: 'app-project-sidebar',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './project.sidebar.html',
  styleUrl: './project.sidebar.css',
})
export class ProjectSidebar {
  readonly auth = inject(Auth);
  readonly open = input(false);
  readonly projectId = input.required<string>();

  readonly sidebarItems = computed(() => {
    const base = `/projects/${this.projectId()}`;
    return [
      { label: 'All projects', route: '/publish' },
      { label: 'Requests', route: `${base}/requests` },
      { label: 'Hub Listing', route: `${base}/hub-listing` },
      { label: 'EndPoints Of Project ', route: `${base}/endpoints` },
      { label: 'Plans & Pricing', route: `${base}/plans` },
      { label: 'Analytics', route: `${base}/analytics` },
      { label: 'Settings', route: `${base}/settings` },
    ];
  });

  logout(): void {
    this.auth.logout();
  }
}