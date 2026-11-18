import { Component, effect, inject, signal } from '@angular/core';
import { RouterOutlet } from '@angular/router';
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
  readonly sidebarOpen = signal(false);

  constructor() {
    effect(() => {
      if (!this.auth.isLoggedIn()) {
        this.sidebarOpen.set(false);
      }
    });
  }

  toggleSidebar(): void {
    this.sidebarOpen.update(open => !open);
  }
}
