import {Component, inject, signal} from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Profile } from './features/profile/pages/profile/profile';
@Component({
  selector: 'app-root',
  imports: [RouterOutlet,Profile],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {}
