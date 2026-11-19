import { Routes } from '@angular/router';
import { Shell } from './layout/shell/shell';

export const routes: Routes = [
  {
    path: '',
    component: Shell,
    children: [
      { path: '', redirectTo: 'auth/login', pathMatch: 'full' },
      {
        path: 'auth',
        loadChildren: () =>
          import('./features/auth/auth.routes').then((m) => m.AUTH_ROUTES),
      },
      {
        path: 'marketplace/api/:idOrSlug',
        loadComponent: () =>
          import('./features/marketplace/pages/api-details/api-details').then(
            (m) => m.ApiDetailsPage
          ),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];