import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { getErrorMessage } from '../../../../core/utils/http-error';
import { ModalShell } from '../../../bounty/components/modal-shell/modal-shell';
import { AdminProjectDetails } from '../../model/AdminProjectDetails';
import { AdminReviewService } from '../../service/AdminReviewService';

@Component({
  selector: 'app-admin-review-details',
  standalone: true,
  imports: [DatePipe, ModalShell, RouterLink],
  templateUrl: './admin-review-details.html',
  styleUrl: './admin-review-details.css',
})
export class AdminReviewDetails implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly adminReviewService = inject(AdminReviewService);

  readonly project = signal<AdminProjectDetails | null>(null);
  readonly loading = signal(true);
  readonly pageError = signal('');
  readonly actionError = signal('');
  readonly successMessage = signal('');
  readonly confirmingApprove = signal(false);
  readonly approving = signal(false);
  readonly showRejectModal = signal(false);
  readonly reason = signal('');
  readonly rejecting = signal(false);
  readonly isPendingReview = computed(() => {
    const project = this.project();
    return !!project && (project.state ?? project.status) === 'PENDING_REVIEW';
  });
  readonly canSubmitRejection = computed(
    () => this.reason().trim().length > 0 && this.reason().length <= 1000 && !this.rejecting()
  );

  private projectId = 0;

  ngOnInit(): void {
    const rawId = this.route.snapshot.paramMap.get('id');
    const projectId = Number(rawId);
    if (!rawId || !Number.isInteger(projectId) || projectId < 1) {
      this.pageError.set('Invalid project ID.');
      this.loading.set(false);
      return;
    }

    this.projectId = projectId;
    this.loadProject();
  }

  loadProject(): void {
    this.loading.set(true);
    this.pageError.set('');
    this.adminReviewService.getProject(this.projectId).subscribe({
      next: (project) => {
        this.project.set(project);
        this.loading.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.pageError.set(getErrorMessage(err, 'Could not load this project.'));
        this.loading.set(false);
      },
    });
  }

  approveProject(): void {
    this.approving.set(true);
    this.actionError.set('');
    this.successMessage.set('');
    this.adminReviewService.approve(this.projectId).subscribe({
      next: (project) => {
        this.project.set(project);
        this.confirmingApprove.set(false);
        this.successMessage.set('Project approved.');
        this.approving.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.actionError.set(getErrorMessage(err, 'Could not approve this project.'));
        this.approving.set(false);
      },
    });
  }

  openRejectModal(): void {
    this.reason.set('');
    this.actionError.set('');
    this.successMessage.set('');
    this.showRejectModal.set(true);
  }

  closeRejectModal(): void {
    if (!this.rejecting()) {
      this.showRejectModal.set(false);
      this.actionError.set('');
    }
  }

  onReasonInput(event: Event): void {
    this.reason.set((event.target as HTMLTextAreaElement).value);
  }

  rejectProject(): void {
    if (!this.canSubmitRejection()) return;

    this.rejecting.set(true);
    this.actionError.set('');
    this.successMessage.set('');
    this.adminReviewService.reject(this.projectId, this.reason()).subscribe({
      next: (project) => {
        this.project.set(project);
        this.showRejectModal.set(false);
        this.successMessage.set('Project rejected.');
        this.rejecting.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.actionError.set(getErrorMessage(err, 'Could not reject this project.'));
        this.rejecting.set(false);
      },
    });
  }
}
