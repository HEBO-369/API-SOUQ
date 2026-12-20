import { Routes } from '@angular/router';
import { Shell } from './layout/shell/shell';
import { loggedInGuard, roleGuard } from './core/guards/role.guard';
import { AppComponent } from './layout/landing-page/app';
import { ProjectLayout } from './layout/new_layout/project.layout/project.layout';
import {Placeholder} from './shared/placeholder/placeholder';

export const routes: Routes = [
  // Project Layout (separate from Shell)
  {
    path: 'projects/:id',
    component: ProjectLayout,
    canActivate: [roleGuard(['seller'])],
    children: [
      { path: '', redirectTo: 'hub-listing', pathMatch: 'full' },
      {
        path: 'requests',
        loadComponent: () =>
          import('./shared/placeholder/placeholder').then(m => m.Placeholder),
        data: { title: 'Requests' },
      },
      {
        path: 'hub-listing',
        loadComponent: () =>
          import('./features/create_project/hub.listing/hub.listing')
            .then(m => m.HubListing),
      },
      {
        path: 'endpoints',
        loadComponent: () =>
          import('./features/create_project/endpoints.list/endpoints.list')
            .then(m => m.EndpointsList),
      },
      {
        path: 'endpoints/:endpointId',
        loadComponent: () =>
          import('./features/create_project/endpoint.detail/endpoint.detail')
            .then(m => m.EndpointDetail),
      },
      {
        path: 'plans',
        loadComponent: () => import('./features/create_project/plans.list/plans.list').then(m => m.PlansList),
      },
      {
        path: 'analytics',
        loadComponent: () =>
          import('./features/analytics/pages/analytics-dashboard/analytics-dashboard')
            .then(m => m.AnalyticsDashboardComponent),
      },
      {
        path: 'settings',
        loadComponent: () =>
          import('./features/create_project/project.settings/project.settings').then(m => m.ProjectSettings),
      },
    ],
  },

  // Main Application Layout
  {
    path: '',
    component: Shell,
    children: [
      {
        path: '',
        component: AppComponent,
      },
      {
        path: 'auth',
        loadChildren: () =>
          import('./features/auth/auth.routes').then(m => m.AUTH_ROUTES),
      },
      {
        path: 'marketplace',
        loadComponent: () =>
          import('./features/marketplace/pages/market-place/market-place')
            .then(m => m.MarketPlace),
      },
      {
        path: 'marketplace/:apiId',
        loadComponent: () =>
          import('./features/marketplace/pages/api-details/api-details-page').then(
            m => m.ApiDetailsPage,
          ),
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

        path: 'bounties/:id',
        loadComponent: () =>
          import('./features/bounty/pages/bounty-details/bounty-details').then(
            m => m.BountyDetails,
          ),
      },
      {
        path: 'publish',
        canActivate: [roleGuard(['seller'])],
        loadComponent: () =>
          import('./features/create_project/my.projects/my.projects')
            .then(m => m.MyProjects),
      },
      {
        path: 'checkout',
        pathMatch: 'full',
        redirectTo: 'marketplace',
      },
      {
        path: 'checkout/success',
        canActivate: [roleGuard(['buyer'])],
        loadComponent: () =>
          import('./features/checkout/pages/checkout-success/checkout-success')
            .then(m => m.CheckoutSuccessPage),
      },
      {
        path: 'checkout/cancel',
        canActivate: [roleGuard(['buyer'])],
        loadComponent: () =>
          import('./features/checkout/pages/checkout-cancel/checkout-cancel')
            .then(m => m.CheckoutCancelPage),
      },
      {
        path: 'checkout/:planId',
        canActivate: [roleGuard(['buyer'])],
        loadComponent: () =>
          import('./features/checkout/pages/checkout-page/checkout-page')
            .then(m => m.CheckoutPage),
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
        path: 'admin/reviews',
        canActivate: [roleGuard(['admin'])],
        loadComponent: () =>
          import('./features/admin/pages/admin-review-list/admin-review-list').then(m => m.AdminReviewList),
      },
      {
        path: 'admin/reviews/:id',
        canActivate: [roleGuard(['admin'])],
        loadComponent: () =>
          import('./features/admin/pages/admin-review-details/admin-review-details')
            .then(m => m.AdminReviewDetails),
      },
      {
        path: 'admin/bounties',
        canActivate: [roleGuard(['admin'])],
        loadComponent: () =>
          import('./features/admin/pages/admin-bounty-review/admin-bounty-review')
            .then(m => m.AdminBountyReview),
      },
      {
        path: 'profile',
        canActivate: [loggedInGuard],
        loadComponent: () =>
          import('./features/profile/pages/profile/profile')
            .then(m => m.Profile),
      },
      {
        path: 'support',
        canActivate: [loggedInGuard],
        loadComponent: () =>
          import('./features/support/pages/support/support')
            .then(m => m.Support),
      },
      {
        path: 'admin/support',
        canActivate: [roleGuard(['admin'])],
        loadComponent: () =>
          import('./features/support/pages/admin-support/admin-support').then(m => m.AdminSupport),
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
      {
        path: 'seller/payouts',
        canActivate: [roleGuard(['seller'])],
        loadComponent: () =>
          import('./features/seller-stripe/pages/seller-payouts/seller-payouts').then(
            m => m.SellerPayoutsPage
          ),
      },
      {
        path: 'seller/stripe/return',
        canActivate: [roleGuard(['seller'])],
        loadComponent: () =>
          import('./features/seller-stripe/pages/seller-stripe-return/seller-stripe-return').then(
            m => m.SellerStripeReturnPage
          ),
      },
      {
        path: 'seller/stripe/refresh',
        canActivate: [roleGuard(['seller'])],
        loadComponent: () =>
          import('./features/seller-stripe/pages/seller-stripe-refresh/seller-stripe-refresh').then(
            m => m.SellerStripeRefreshPage
          ),
      },
      { path: '**', redirectTo: '404' },
    ],
  },
];
