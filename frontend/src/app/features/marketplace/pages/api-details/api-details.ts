import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { ApiDetails } from '../../model/api-details.model';
import { MarketplaceService } from '../../service/marketplace.service';

type DetailsTab = 'overview' | 'endpoints' | 'pricing';

@Component({
  selector: 'app-api-details',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './api-details.html',
  styleUrls: ['./api-details.css'],
})
export class ApiDetailsPage implements OnInit {
  api: ApiDetails | null = null;
  loading = true;
  errorMessage = '';
  activeTab: DetailsTab = 'overview';

  constructor(
    private route: ActivatedRoute,
    private marketplaceService: MarketplaceService
  ) {}

  ngOnInit(): void {
    const idOrSlug = this.route.snapshot.paramMap.get('idOrSlug');
    if (!idOrSlug) {
      this.errorMessage = 'Invalid API identifier.';
      this.loading = false;
      return;
    }

    const request$ = /^\d+$/.test(idOrSlug)
      ? this.marketplaceService.getApiDetailsById(Number(idOrSlug))
      : this.marketplaceService.getApiDetailsBySlug(idOrSlug);

    request$.subscribe({
      next: (data) => {
        this.api = data;
        this.loading = false;
      },
      error: (err) => {
        this.errorMessage =
          err.status === 404
            ? 'API project not found.'
            : 'Failed to load API details. Please try again.';
        this.loading = false;
      },
    });
  }

  setTab(tab: DetailsTab): void {
    this.activeTab = tab;
  }

  methodClass(method: string): string {
    return `method-${(method || 'get').toLowerCase()}`;
  }
}