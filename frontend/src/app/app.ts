import {Component, inject, signal} from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Profile } from './features/profile/pages/profile/profile';
import { AdminManagementComponent } from './features/admin/pages/admin-management-component/admin-management-component';
import { MyProjects } from './features/create_project/my.projects/my.projects';
import { ProjectSidebar } from './layout/new_layout/project.sidebar/project.sidebar';
@Component({
  selector: 'app-root',
  imports: [RouterOutlet,Profile,AdminManagementComponent,MyProjects,ProjectSidebar],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {}
