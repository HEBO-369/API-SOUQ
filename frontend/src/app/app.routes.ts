import { Routes } from '@angular/router';
import {Shell} from './layout/shell/shell';
import { AppComponent } from './layout/landing-page/app';
export const routes: Routes = [
  {
    path: '',
    component: Shell,
    children: [
      { path: '', component: AppComponent
       },
      { path: '', redirectTo: 'auth/login', pathMatch: 'full' },
      {
        path: 'auth',
        loadChildren: () =>
          import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
