import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Navbar } from '../../navbar/navbar';
import { Footer } from '../../footer/footer';
import { ProjectSidebar } from '../project.sidebar/project.sidebar';
import { ProjectStore } from '../../../features/create_project/ProjectStore';
@Component({
  selector: 'app-project-layout',
  standalone: true,
  imports: [RouterOutlet, Navbar, Footer, ProjectSidebar],
  templateUrl: './project.layout.html',
  styleUrl: './project.layout.css',
})
export class ProjectLayout {
  readonly projectId = signal('');
  readonly sidebarOpen = signal(false);
  private readonly store = inject(ProjectStore);

  constructor() {
    inject(ActivatedRoute).paramMap.pipe(takeUntilDestroyed()).subscribe(params => {
      const id = params.get('id')!;
      this.projectId.set(id);
      this.store.load(Number(id));
    });
  }

  toggleSidebar(): void {
    this.sidebarOpen.update(open => !open);
  }
}
