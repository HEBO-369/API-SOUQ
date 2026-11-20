import {Component, inject, signal} from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Profile } from './features/profile/pages/profile/profile';
import { AdminManagementComponent } from './features/admin/pages/admin-management-component/admin-management-component';
@Component({
  selector: 'app-root',
  imports: [RouterOutlet,Profile,AdminManagementComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {}
