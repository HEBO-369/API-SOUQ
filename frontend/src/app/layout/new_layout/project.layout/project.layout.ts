import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterOutlet } from '@angular/router';
import { Navbar } from '../../navbar/navbar';
import { Footer } from '../../footer/footer';
import { ProjectSidebar } from '../project.sidebar/project.sidebar';
import { ProjectStore } from '../../../features/create_project/ProjectStore';
// import { ProjectSidebar } from '../project-sidebar/project-sidebar';
// import { ProjectSidebar } from '../project.sidebar/project.sidebar';
// import { RouterOutlet } from '@angular/router';
@Component({
  selector: 'app-project-layout',
  standalone: true,
  imports: [RouterOutlet, Navbar, Footer, ProjectSidebar],
  templateUrl: './project.layout.html',
  styleUrl: './project.layout.css',
})
export class ProjectLayout {
  readonly projectId = inject(ActivatedRoute).snapshot.paramMap.get('id')!;
  readonly sidebarOpen = signal(false);
private readonly store = inject(ProjectStore);
constructor() {
  this.store.load(Number(this.projectId));
}
  toggleSidebar(): void {
    this.sidebarOpen.update(open => !open);
  }
}