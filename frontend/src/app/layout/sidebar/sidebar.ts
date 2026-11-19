import { Component, computed, inject, input } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { Auth } from '../../core/services/auth';

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar {
  readonly auth = inject(Auth);
  readonly open = input(false);

  logout(): void {
    this.auth.logout();
  }

  readonly sidebarItems = computed(() => {
    const user = this.auth.currentUser();
    if (!user) {
      return null;
    }

    if (user.role === 'buyer') {
      return [
        { label: 'Consumer Dashboard', route: '/consumer/dashboard' },
        { label: 'Submit Bounty', route: '/bounties/submit' },
        { label: 'Support Tickets', route: '/support' },
        { label: 'Edit Profile', route: '/profile' },
      ];
    }

    if (user.role === 'seller') {
      return [
        { label: 'Developer Dashboard', route: '/seller/dashboard' },
        { label: 'Upload/Publish API', route: '/publish' },
        { label: 'Bounty Board', route: '/bounties' },
        { label: 'Support Tickets', route: '/support' },
        { label: 'Edit Profile', route: '/profile' },
      ];
    }

    if (user.role === 'admin') {
      return [
        { label: 'Code Review', route: '/admin/code-review' },
        { label: 'User Management', route: '/admin/users' },
        { label: 'Support Tickets (Admin)', route: '/admin/support' },
        { label: 'Edit Profile', route: '/profile' },
      ];
    }

    return null;
  });
}
