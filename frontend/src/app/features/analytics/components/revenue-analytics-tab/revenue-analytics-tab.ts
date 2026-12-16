import { Component, Input, OnChanges, SimpleChanges, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RevenueAnalytics } from '../../models/analytics';
import { VendorAnalyticsService } from '../../services/vendor-analytics';

@Component({
  selector: 'app-revenue-analytics-tab',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './revenue-analytics-tab.html',
  styleUrl: './revenue-analytics-tab.css',
})
export class RevenueAnalyticsTabComponent implements OnChanges {
  @Input({ required: true }) apiId!: number;
  private readonly analyticsService = inject(VendorAnalyticsService);

  range = signal('30d');
  data = signal<RevenueAnalytics | null>(null);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['apiId'] && this.apiId) {
      this.load();
    }
  }

  setRange(r: string): void {
    this.range.set(r);
    this.load();
  }

  private load(): void {
    this.analyticsService.getRevenueAnalytics(this.apiId, this.range()).subscribe({
      next: (res) => this.data.set(res),
    });
  }
}