import { DecimalPipe } from '@angular/common';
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
    DecimalPipe,
    EndpointsSidebarComponent,
    EndpointPlaygroundComponent,
    EndpointDocsPanelComponent,
    ApiOverviewTabComponent,
    ApiPricingTabComponent,
  ],
  template: `
    <div class="details-shell">
      @if (loading()) {
        <div class="state-box" role="status">Loading API project details...</div>
      } @else if (notFound()) {
        <div class="state-box error" role="alert">
          <h2>API Project Not Found</h2>
          <p>The API you requested does not exist or is not currently published.</p>
          <a routerLink="/marketplace" class="btn">Back to Marketplace</a>
        </div>
      } @else if (error()) {
        <div class="state-box error" role="alert">
          <h2>Something went wrong</h2>
          <p>{{ error() }}</p>
          <a routerLink="/marketplace" class="btn">Back to Marketplace</a>
        </div>
      } @else if (api(); as project) {
        <header class="project-header">
          <div class="project-row">
            <div class="identity">
              <div class="api-icon" aria-hidden="true">
                {{ project.title.charAt(0).toUpperCase() }}
                @if (project.thumbnailUrl) {
                  <img [src]="project.thumbnailUrl" alt="" (error)="thumbnail.hidden = true" #thumbnail>
                }
              </div>
              <div>
                <a routerLink="/marketplace">← Marketplace</a>
                <div class="title-row">
                  <h1>{{ project.title }}</h1>
                  @if (project.hostingType) {
                    <span class="hosting" [class.hosted]="project.hostingType === 'HOSTED'">
                      {{ project.hostingType }}
                    </span>
                  }
                </div>
              </div>
            </div>
            @if (project.analytics; as stats) {
              <dl>
                <div><dt>Requests</dt><dd>{{ stats.totalRequests ?? 0 | number }}</dd></div>
                <div><dt>Success rate</dt><dd>{{ ((stats.successRate ?? 0) * 100) | number: '1.0-1' }}%</dd></div>
                <div><dt>Avg. latency</dt><dd>{{ stats.averageLatencyMs ?? 0 | number: '1.0-0' }} ms</dd></div>
              </dl>
            }
            <button type="button" class="btn" [disabled]="!project.plans.length"
              (click)="onSubscribe(project.plans[0])">
              {{ project.plans.length ? 'Subscribe to run' : 'No plans available' }}
            </button>
          </div>
          <nav class="view-tabs" aria-label="API sections">
            <button type="button" [attr.aria-pressed]="activeTab() === 'endpoints'" (click)="activeTab.set('endpoints')">
              Endpoints <span>{{ project.endpoints.length }}</span>
            </button>
            <button type="button" [attr.aria-pressed]="activeTab() === 'overview'" (click)="activeTab.set('overview')">
              Overview
            </button>
            <button type="button" [attr.aria-pressed]="activeTab() === 'pricing'" (click)="activeTab.set('pricing')">
              Pricing <span>{{ project.plans.length }}</span>
            </button>
          </nav>
        </header>
        @if (activeTab() === 'endpoints') {
          @if (project.endpoints.length) {
            <div class="workspace">
              <app-endpoints-sidebar
                [endpoints]="project.endpoints"
                [selectedId]="selectedEndpoint()?.id ?? null"
                (selectEndpoint)="selectedEndpoint.set($event)"
              />
              <app-endpoint-playground [endpoint]="selectedEndpoint()" [apiSlug]="project.slug">
                <app-endpoint-docs-panel
                  [endpoint]="selectedEndpoint()"
                  [collapsed]="!docsOpen()"
                  (toggle)="docsOpen.set(!docsOpen())"
                />
              </app-endpoint-playground>
            </div>
          } @else {
            <div class="state-box">No endpoints have been published for this API yet.</div>
          }
        } @else if (activeTab() === 'overview') {
          <app-api-overview-tab [api]="project" />
        } @else {
          <app-api-pricing-tab [plans]="project.plans" (subscribe)="onSubscribe($event)" />
        }
      }
    </div>
  `,
  styleUrl: './api-details-page.css',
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
  /** The documentation and code preview can be collapsed independently. */
  readonly docsOpen = signal(true);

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
    if (!plan) return;
    this.router.navigate(['/checkout', plan.id]);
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