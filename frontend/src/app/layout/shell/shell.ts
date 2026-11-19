import { Component, DestroyRef, effect, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { filter } from 'rxjs';
import { Navbar } from '../navbar/navbar';
import { Sidebar } from '../sidebar/sidebar';
import { Footer } from '../footer/footer';
import { Auth } from '../../core/services/auth';
@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [
    RouterOutlet , Navbar , Sidebar , Footer
  ],
  templateUrl: './shell.html',
  styleUrl: './shell.css',
})
export class Shell {
  readonly auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  readonly sidebarOpen = signal(false);
  readonly isLanding = signal(this.router.url === '/' || this.router.url === '');

  constructor() {
    effect(() => {
      if (!this.auth.isLoggedIn()) {
        this.sidebarOpen.set(false);
      }
    });

    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(event => {
        const url = event.urlAfterRedirects.split('?')[0];
        this.isLanding.set(url === '/');
      });
  }

  toggleSidebar(): void {
    this.sidebarOpen.update(open => !open);
  }
}
