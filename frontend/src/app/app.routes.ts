import { Routes } from '@angular/router';
import {Shell} from './layout/shell/shell';

export const routes: Routes = [
  {
    path: '',
    component: Shell,
    children: [
      { path: '', redirectTo: 'marketplace', pathMatch: 'full' },
      {
        path: 'marketplace',
        loadChildren: () =>
          import('./features/marketplace/marketplace.routes').then(m => m.MARKETPLACE_ROUTES),
      },
      {
        path: 'auth',
        loadChildren: () =>
          import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
