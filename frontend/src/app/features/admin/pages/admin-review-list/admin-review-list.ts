import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../../core/utils/http-error';
import { AdminProjectSummary } from '../../model/AdminProjectSummary';
import { AdminReviewService } from '../../service/AdminReviewService';

@Component({
  selector: 'app-admin-review-list',
  standalone: true,
  imports: [DatePipe, RouterLink],
  templateUrl: './admin-review-list.html',
  styleUrl: './admin-review-list.css',
})
export class AdminReviewList implements OnInit {
  private readonly adminReviewService = inject(AdminReviewService);

  readonly statuses = ['PENDING_REVIEW', 'PUBLISHED', 'REJECTED'];
  projects = signal<AdminProjectSummary[]>([]);
  totalElements = signal(0);
  page = signal(0);
  size = signal(20);
  status = signal('PENDING_REVIEW');
  loading = signal(false);
  error = signal('');

  ngOnInit(): void {
    this.loadProjects();
  }

  loadProjects(pageToLoad = this.page()): void {
    this.loading.set(true);
    this.error.set('');

    this.adminReviewService.getProjects(this.status(), pageToLoad, this.size()).subscribe({
      next: (result) => {
        this.projects.set(result.content);
        this.totalElements.set(result.totalElements);
        this.page.set(result.number);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.error.set(getErrorMessage(err, 'Could not load projects for review.'));
        this.loading.set(false);
      },
    });
  }

  onStatusChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    this.status.set(select.value);
    this.page.set(0);
    this.loadProjects(0);
  }

  previousPage(): void {
    if (this.page() > 0) {
      this.loadProjects(this.page() - 1);
    }
  }

  nextPage(): void {
    if ((this.page() + 1) * this.size() < this.totalElements()) {
      this.loadProjects(this.page() + 1);
    }
  }
}
