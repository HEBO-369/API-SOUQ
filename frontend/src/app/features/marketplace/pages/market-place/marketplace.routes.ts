import { Routes } from '@angular/router';

export const MARKETPLACE_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./pages/marketplace-list/marketplace-list').then(m => m.MarketplaceList),
  },
  // TODO(api-details): add the details page route when it's built.
  // { path: ':slug', loadComponent: () => import('./pages/api-details/api-details').then(m => m.ApiDetails) },
];
