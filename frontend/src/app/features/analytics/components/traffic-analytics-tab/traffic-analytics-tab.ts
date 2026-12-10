import {
  Component,
  ElementRef,
  Input,
  OnChanges,
  OnDestroy,
  SimpleChanges,
  ViewChild,
  inject,
  signal,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Chart, registerables } from 'chart.js';
import {
  AnalyticsFilterParams,
  FilterOptions,
  RequestLogRow,
  TrafficOverview,
} from '../../models/analytics';
import { VendorAnalyticsService } from '../../services/vendor-analytics';

Chart.register(...registerables);

@Component({
  selector: 'app-traffic-analytics-tab',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './traffic-analytics-tab.html',
  styleUrl: './traffic-analytics-tab.css',
})
export class TrafficAnalyticsTabComponent implements OnChanges, OnDestroy {
  @Input({ required: true }) apiId!: number;
  @ViewChild('trafficCanvas') trafficCanvas?: ElementRef<HTMLCanvasElement>;

  private readonly analyticsService = inject(VendorAnalyticsService);
  private chartInstance?: Chart;

  readonly timeRanges = ['1h', '3h', '12h', '24h', '7d', '30d', '90d'];
  readonly timezones = ['UTC', 'Africa/Cairo', 'America/New_York', 'Europe/London', 'Asia/Dubai'];

  filters: AnalyticsFilterParams = {
    range: '7d',
    timezone: 'UTC',
    endpointId: null,
    buyerId: null,
    method: null,
    statusCode: null,
    countryCode: null,
  };

  filterOptions = signal<FilterOptions | null>(null);
  overview = signal<TrafficOverview | null>(null);
  logs = signal<RequestLogRow[]>([]);

  currentPage = signal(0);
  pageSize = signal(10);
  totalElements = signal(0);
  totalPages = signal(0);
  loading = signal(false);

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['apiId'] && this.apiId) {
      this.loadFilterOptions();
      this.reloadAll();
    }
  }

  ngOnDestroy(): void {
    this.chartInstance?.destroy();
  }

  setRange(range: string): void {
    this.filters.range = range;
    this.currentPage.set(0);
    this.reloadAll();
  }

  onFilterChanged(): void {
    this.currentPage.set(0);
    this.reloadAll();
  }

  changePage(newPage: number): void {
    if (newPage < 0 || newPage >= this.totalPages()) return;
    this.currentPage.set(newPage);
    this.loadLogs();
  }

  onPageSizeChange(newSize: number): void {
    this.pageSize.set(Number(newSize));
    this.currentPage.set(0);
    this.loadLogs();
  }

  private loadFilterOptions(): void {
    this.analyticsService.getFilterOptions(this.apiId).subscribe({
      next: (opts) => this.filterOptions.set(opts),
    });
  }

  private reloadAll(): void {
    this.loading.set(true);
    this.analyticsService.getTrafficOverview(this.apiId, this.filters).subscribe({
      next: (data) => {
        this.overview.set(data);
        this.loading.set(false);
        setTimeout(() => this.renderChart(data));
      },
      error: () => this.loading.set(false),
    });

    this.loadLogs();
  }

  private loadLogs(): void {
    this.analyticsService
      .getRequestLogs(this.apiId, this.filters, this.currentPage(), this.pageSize())
      .subscribe({
        next: (pageData) => {
          this.logs.set(pageData.content);
          this.totalElements.set(pageData.totalElements);
          this.totalPages.set(pageData.totalPages);
        },
      });
  }

  private renderChart(data: TrafficOverview): void {
    if (!this.trafficCanvas) return;
    this.chartInstance?.destroy();

    const labels = data.series.map((b) =>
      data.granularity === 'day'
        ? b.timestamp.slice(0, 10)
        : b.timestamp.slice(11, 16)
    );

    this.chartInstance = new Chart(this.trafficCanvas.nativeElement, {
      type: 'line',
      data: {
        labels,
        datasets: [
          {
            label: 'API Calls',
            data: data.series.map((b) => b.apiCalls),
            borderColor: '#2e9e7b',
            backgroundColor: 'rgba(46, 158, 123, 0.14)',
            borderWidth: 2.5,
            tension: 0.25,
            fill: true,
            yAxisID: 'y',
          },
          {
            label: 'Errors',
            data: data.series.map((b) => b.errors),
            borderColor: '#ef4444',
            backgroundColor: 'rgba(239, 68, 68, 0.12)',
            borderWidth: 2.5,
            tension: 0.25,
            yAxisID: 'y',
          },
          {
            label: 'Avg Latency (ms)',
            data: data.series.map((b) => b.avgLatencyMs),
            borderColor: '#f5a623',
            borderDash: [5, 4],
            borderWidth: 2,
            tension: 0.25,
            yAxisID: 'y1',
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        interaction: { mode: 'index', intersect: false },
        plugins: {
          legend: {
            position: 'bottom',
            labels: {
              color: '#081733',
              font: { family: "'JetBrains Mono', monospace", weight: 'bold', size: 12 },
            },
          },
        },
        scales: {
          x: {
            ticks: { color: '#334155', font: { family: "'JetBrains Mono', monospace", size: 11 } },
            grid: { color: 'rgba(0,0,0,0.06)' },
          },
          y: {
            type: 'linear',
            position: 'left',
            beginAtZero: true,
            ticks: { color: '#081733', font: { family: "'JetBrains Mono', monospace", size: 11 } },
          },
          y1: {
            type: 'linear',
            position: 'right',
            beginAtZero: true,
            grid: { drawOnChartArea: false },
            ticks: {
              color: '#b45309',
              callback: (v) => `${v} ms`,
              font: { family: "'JetBrains Mono', monospace", size: 11 },
            },
          },
        },
      },
    });
  }
}