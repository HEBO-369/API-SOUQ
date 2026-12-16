import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TrafficAnalyticsTabComponent } from '../../components/traffic-analytics-tab/traffic-analytics-tab';
import { UserAnalyticsTabComponent } from '../../components/user-analytics-tab/user-analytics-tab';
import { RevenueAnalyticsTabComponent } from '../../components/revenue-analytics-tab/revenue-analytics-tab';

type AnalyticsTab = 'traffic' | 'users' | 'revenue';

@Component({
  selector: 'app-analytics-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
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
  selectedApiId = signal<number>(1);

  // Replace with your SellerProjectsService call to populate vendor's APIs
  vendorApis = signal<{ id: number; title: string; version: string }[]>([
    { id: 1, title: 'Receipt OCR (Arabic)', version: 'v1' },
  ]);

  ngOnInit(): void {
    const paramId = this.route.snapshot.paramMap.get('apiId');
    if (paramId) {
      this.selectedApiId.set(Number(paramId));
    }
  }

  onApiChange(apiId: number): void {
    this.selectedApiId.set(Number(apiId));
  }
}