import { Routes } from '@angular/router';
import { Shell } from './layout/shell/shell';
import { loggedInGuard, roleGuard } from './core/guards/role.guard';
import { AppComponent } from './layout/landing-page/app';

export const routes: Routes = [
  {
    path: '',
    component: Shell,
    children: [
//       { path: '', redirectTo: 'marketplace', pathMatch: 'full' },
//       {
//         path: 'marketplace',
//         loadChildren: () =>
//           import('./features/marketplace/marketplace.routes').then(m => m.MARKETPLACE_ROUTES),
//       },

      { path: '', component: AppComponent
       },
      {
        path: 'auth',
        loadChildren: () =>
          import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES),
      },
      {
        path: 'marketplace',
        loadComponent: () =>
          import('./features/marketplace/pages/market-place/market-place').then(m => m.MarketPlace),
      },
      {
        path: 'marketplace/:apiId',
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'API Details & Sandbox' },
      },
      {
        path: 'bounties',
        loadComponent: () =>
          import('./features/bounty/pages/bounty/bounty').then(m => m.Bounty),
      },
      // TODO(other-task): add the bounty details route for /bounties/:id
      {
        path: 'bounties/submit',
        canActivate: [roleGuard(['buyer'])],
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'Submit Bounty' },
      },
      {
        path: 'publish',
        canActivate: [roleGuard(['seller'])],
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'Upload/Publish API' },
      },
      {
        path: 'checkout',
        canActivate: [roleGuard(['buyer'])],
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'Checkout & Subscribe' },
      },
      {
        path: 'consumer/dashboard',
        canActivate: [roleGuard(['buyer'])],
        loadComponent: () =>
          import('./features/buyer/pages/buyer/buyer').then(m => m.Buyer),
      },
      {
        path: 'seller/dashboard',
        canActivate: [roleGuard(['seller'])],
        loadComponent: () =>
          import('./features/seller/pages/seller/seller').then(m => m.Seller),
      },
      {
        path: 'admin/code-review',
        canActivate: [roleGuard(['admin'])],
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'Admin Code Review' },
      },
      {
        path: 'admin/users',
        canActivate: [roleGuard(['admin'])],
        loadComponent: () =>
          import('./features/admin/pages/admin-management-component/admin-management-component')
            .then(m => m.AdminManagementComponent),
      },
      {
        path: 'profile',
        canActivate: [loggedInGuard],
        loadComponent: () =>
          import('./features/profile/pages/profile/profile').then(m => m.Profile),
      },
      {
        path: 'support',
        canActivate: [loggedInGuard],
        loadComponent: () =>
          import('./features/support/pages/support/support').then(m => m.Support),
      },
      {
        path: 'admin/support',
        canActivate: [roleGuard(['admin'])],
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'Support Tickets (Admin)' },
      },
      {
        path: 'docs',
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'Docs' },
      },
      {
        path: 'terms',
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'Terms' },
      },
      {
        path: 'forbidden',
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'Forbidden' },
      },
      {
        path: '404',
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: '404 - Page Not Found' },
      },
      {
        path: 'seller/dashboard',
        canActivate: [roleGuard(['seller'])],
        loadComponent: () =>
          import('./features/seller/pages/seller/seller').then(m => m.Seller),
      },
      {
        path: 'seller/analytics',
        canActivate: [roleGuard(['seller'])],
        loadComponent: () =>
          import('./features/analytics/pages/analytics-dashboard/analytics-dashboard').then(
            m => m.AnalyticsDashboardComponent
          ),
      },
      {
        path: 'seller/analytics/:apiId',
        canActivate: [roleGuard(['seller'])],
        loadComponent: () =>
          import('./features/analytics/pages/analytics-dashboard/analytics-dashboard').then(
            m => m.AnalyticsDashboardComponent
          ),
      },
      { path: '**', redirectTo: '404' },
    ],
  },
];
