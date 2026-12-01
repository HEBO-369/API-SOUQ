import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  ApiDetailsDto,
  ApiEndpointDto,
  SubscriptionPlanDto,
} from '../market-place/models/marketplace.models';
import { MarketplaceApi } from '../market-place/services/marketplace-api';
import { ApiOverviewTabComponent } from './components/api-overview-tab/api-overview-tab';
import { ApiPricingTabComponent } from './components/api-pricing-tab/api-pricing-tab';
import { EndpointDocsPanelComponent } from './components/endpoint-docs-panel/endpoint-docs-panel';
import { EndpointPlaygroundComponent } from './components/endpoint-playground/endpoint-playground';
import { EndpointsSidebarComponent } from './components/endpoints-sidebar/endpoints-sidebar';

type MainTab = 'endpoints' | 'overview' | 'pricing';

@Component({
  selector: 'app-api-details-page',
  standalone: true,
  imports: [
    RouterLink,
    EndpointsSidebarComponent,
    EndpointPlaygroundComponent,
    EndpointDocsPanelComponent,
    ApiOverviewTabComponent,
    ApiPricingTabComponent,
  ],
  template: `
    <div class="details-shell">
      @if (loading()) {
        <div class="state-box">Loading API project details...</div>
      } @else if (notFound()) {
        <div class="state-box error">
          <h2>API Project Not Found</h2>
          <p>The API you requested does not exist or is not currently published.</p>
          <a routerLink="/marketplace" class="back-btn">Back to Marketplace</a>
        </div>
      } @else if (error()) {
        <div class="state-box error">
          <h2>Something went wrong</h2>
          <p>{{ error() }}</p>
          <a routerLink="/marketplace" class="back-btn">Back to Marketplace</a>
        </div>
      } @else if (api(); as project) {
        <header class="top-bar">
          <div class="breadcrumb">
            <a routerLink="/marketplace">Marketplace</a>
            <span>/</span>
            <strong>{{ project.title }}</strong>
            @if (project.hostingType) {
              <span class="host-badge" [class.hosted]="project.hostingType === 'HOSTED'">
                {{ project.hostingType }}
              </span>
            }
          </div>

          <div class="top-actions">
            <nav class="view-tabs">
              <button type="button" [class.active]="activeTab() === 'endpoints'" (click)="activeTab.set('endpoints')">
                Endpoints ({{ project.endpoints.length }})
              </button>
              <button type="button" [class.active]="activeTab() === 'overview'" (click)="activeTab.set('overview')">
                API Overview
              </button>
              <button type="button" [class.active]="activeTab() === 'pricing'" (click)="activeTab.set('pricing')">
                Pricing ({{ project.plans.length }})
              </button>
            </nav>

            <button type="button" class="subscribe-cta" (click)="onSubscribe(project.plans.length ? project.plans[0] : null)">
              Subscribe to run
            </button>
          </div>
        </header>

        @if (activeTab() === 'endpoints') {
          <div class="rapid-layout">
            <app-endpoints-sidebar
              [endpoints]="project.endpoints"
              [selectedId]="selectedEndpoint()?.id ?? null"
              (selectEndpoint)="selectedEndpoint.set($event)"
            />

            <app-endpoint-playground
              [endpoint]="selectedEndpoint()"
              [apiSlug]="project.slug"
            />

            <app-endpoint-docs-panel [endpoint]="selectedEndpoint()" />
          </div>
        } @else if (activeTab() === 'overview') {
          <app-api-overview-tab [api]="project" />
        } @else {
          <app-api-pricing-tab [plans]="project.plans" (subscribe)="onSubscribe($event)" />
        }
      }
    </div>
  `,
  styles: [`
    .details-shell { max-width: 1400px; margin: 0 auto; padding: 20px; display: flex; flex-direction: column; gap: 16px; }
    .top-bar { background: #fff; border: 1px solid #e2e8f0; border-radius: 10px; padding: 14px 18px; display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 12px; }
    .breadcrumb { display: flex; align-items: center; gap: 8px; font-size: 0.92rem; color: #475569; }
    .breadcrumb a { color: #1d4ed8; text-decoration: none; font-weight: 500; }
    .breadcrumb strong { color: #0f172a; }
    .host-badge { font-size: 0.72rem; font-weight: 700; padding: 2px 8px; border-radius: 999px; background: #e2e8f0; color: #334155; }
    .host-badge.hosted { background: #dcfce7; color: #15803d; }
    .top-actions { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
    .view-tabs { display: flex; gap: 6px; }
    .view-tabs button { padding: 7px 12px; border: 1px solid #e2e8f0; border-radius: 6px; background: #f8fafc; color: #334155; cursor: pointer; font-size: 0.85rem; font-weight: 600; }
    .view-tabs button.active { background: #eff6ff; border-color: #93c5fd; color: #1d4ed8; }
    .subscribe-cta { padding: 8px 16px; border: none; border-radius: 6px; background: #1d4ed8; color: #fff; font-weight: 600; font-size: 0.88rem; cursor: pointer; }
    .subscribe-cta:hover { background: #1e40af; }
    .rapid-layout { display: grid; grid-template-columns: 260px minmax(0, 1fr) 310px; gap: 16px; align-items: start; }
    @media (max-width: 1080px) { .rapid-layout { grid-template-columns: 1fr; } }
    .state-box { background: #fff; border: 1px solid #e2e8f0; border-radius: 10px; padding: 40px 24px; text-align: center; color: #334155; }
    .state-box h2 { margin: 0 0 8px; font-family: var(--sans); font-size: 1.4rem; }
    .back-btn { display: inline-block; margin-top: 14px; padding: 9px 16px; background: #1d4ed8; color: #fff; border-radius: 6px; text-decoration: none; font-weight: 600; }
  `]
})
export class ApiDetailsPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly marketplaceApi = inject(MarketplaceApi);

  readonly loading = signal(true);
  readonly notFound = signal(false);
  readonly error = signal<string | null>(null);
  readonly api = signal<ApiDetailsDto | null>(null);
  readonly activeTab = signal<MainTab>('endpoints');
  readonly selectedEndpoint = signal<ApiEndpointDto | null>(null);

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const idOrSlug = params.get('apiId');
      if (!idOrSlug) {
        this.notFound.set(true);
        this.loading.set(false);
        return;
      }
      this.loadDetails(idOrSlug);
    });
  }

  onSubscribe(plan: SubscriptionPlanDto | null): void {
    const project = this.api();
    if (!project) return;
    this.router.navigate(['/checkout'], {
      queryParams: { apiId: project.id, ...(plan ? { planId: plan.id } : {}) },
    });
  }

  private loadDetails(idOrSlug: string): void {
    this.loading.set(true);
    this.notFound.set(false);
    this.error.set(null);

    this.marketplaceApi.getProjectDetails(idOrSlug).subscribe({
      next: res => {
        this.api.set(res);
        this.selectedEndpoint.set(res.endpoints[0] ?? null);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.api.set(null);
        if (err.status === 404) {
          this.notFound.set(true);
        } else {
          this.error.set(
            err.status === 0
              ? 'Cannot reach the server. Make sure the backend is running.'
              : (err.error?.message ?? 'Failed to load API project details.'),
          );
        }
        this.loading.set(false);
      },
    });
  }
}