import { Component, Input, OnChanges, SimpleChanges, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UserAnalytics } from '../../models/analytics';
import { VendorAnalyticsService } from '../../services/vendor-analytics';

@Component({
  selector: 'app-user-analytics-tab',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './user-analytics-tab.html',
  styleUrl: './user-analytics-tab.css',
})
export class UserAnalyticsTabComponent implements OnChanges {
  @Input({ required: true }) apiId!: number;
  private readonly analyticsService = inject(VendorAnalyticsService);

  data = signal<UserAnalytics | null>(null);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['apiId'] && this.apiId) {
      this.analyticsService.getUserAnalytics(this.apiId).subscribe({
        next: (res) => this.data.set(res),
      });
    }
  }

  quotaPct(used: number, limit: number | null): number {
    if (!limit || limit <= 0) return 0;
    return Math.min(100, Math.round((used / limit) * 100));
  }
}