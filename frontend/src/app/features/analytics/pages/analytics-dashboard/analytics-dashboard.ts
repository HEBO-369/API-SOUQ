import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { TrafficAnalyticsTabComponent } from '../../components/traffic-analytics-tab/traffic-analytics-tab';
import { UserAnalyticsTabComponent } from '../../components/user-analytics-tab/user-analytics-tab';
import { RevenueAnalyticsTabComponent } from '../../components/revenue-analytics-tab/revenue-analytics-tab';

type AnalyticsTab = 'traffic' | 'users' | 'revenue';

@Component({
  selector: 'app-analytics-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    TrafficAnalyticsTabComponent,
    UserAnalyticsTabComponent,
    RevenueAnalyticsTabComponent,
  ],
  templateUrl: './analytics-dashboard.html',
  styleUrl: './analytics-dashboard.css',
})
export class AnalyticsDashboardComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);

  activeTab = signal<AnalyticsTab>('traffic');
  selectedApiId = signal<number>(0);

  ngOnInit(): void {
    this.route.parent?.paramMap.subscribe((params) => {
      const id = params.get('id');
      if (id) {
        this.selectedApiId.set(Number(id));
      }
    });
  }
}