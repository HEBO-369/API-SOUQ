import { DecimalPipe } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  inject,
  signal,
} from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ProjectService } from '../../../create_project/ProjectService';
import { Project } from '../../../create_project/model';
import {
  Bounty,
  BountyApiError,
  BountySubmissionResponse,
} from '../../models/bounty.model';
import { BountyService } from '../../services/bounty.service';

@Component({
  selector: 'app-apply-bounty',
  standalone: true,
  imports: [DecimalPipe, ReactiveFormsModule, RouterLink],
  templateUrl: './apply-bounty.html',
  styleUrl: './apply-bounty.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ApplyBounty implements OnInit {
  @Input({ required: true }) bounty!: Bounty;
  @Input() showBountySummary = true;
  @Input() showCloseButton = true;
  @Output() closed = new EventEmitter<void>();
  @Output() submitted = new EventEmitter<BountySubmissionResponse>();

  private readonly fb = inject(FormBuilder);
  private readonly service = inject(BountyService);
  private readonly projectService = inject(ProjectService);
  private readonly destroyRef = inject(DestroyRef);

  readonly activeApis = signal<Project[]>([]);
  readonly apisLoading = signal(true);
  readonly apisError = signal('');
  readonly isSending = signal(false);
  readonly success = signal(false);
  readonly errorMessage = signal('');

  readonly form = this.fb.nonNullable.group({
    apiId: ['', [Validators.required]],
    codePayload: ['', [Validators.maxLength(50000)]],
  });

  ngOnInit(): void {
    this.loadSellerApis();
  }

  loadSellerApis(): void {
    this.apisLoading.set(true);
    this.apisError.set('');
    this.projectService
      .getMyProjects()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (projects) => {
          const active = (projects ?? []).filter((p) => this.isApiActive(p));
          this.activeApis.set(active);
          this.apisLoading.set(false);
        },
        error: () => {
          this.activeApis.set([]);
          this.apisLoading.set(false);
          this.apisError.set('Could not load your APIs. Please try again.');
        },
      });
  }

  apiError(): string {
    const control = this.form.controls.apiId;
    if (control.hasError('required')) return 'Please select one of your active APIs.';
    return '';
  }

  notesError(): string {
    const control = this.form.controls.codePayload;
    if (control.hasError('maxlength')) return 'Notes must not exceed 50,000 characters.';
    return '';
  }

  submit(): void {
    this.form.markAllAsTouched();
    this.errorMessage.set('');
    this.success.set(false);
    if (this.form.invalid) return;

    const raw = this.form.getRawValue();
    const notes = raw.codePayload.trim();

    this.isSending.set(true);
    this.service
      .submitBountySolution(this.bounty.id, {
        apiId: Number(raw.apiId),
        codePayload: notes ? notes : null,
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (created) => {
          this.isSending.set(false);
          this.success.set(true);
          this.form.reset({ apiId: '', codePayload: '' });
          this.submitted.emit(created);
        },
        error: (err: BountyApiError) => {
          this.isSending.set(false);
          const fieldMsg = err?.fieldErrors?.apiId || err?.fieldErrors?.codePayload;
          this.errorMessage.set(
            fieldMsg || err?.message || 'Could not submit your solution. Please try again.',
          );
        },
      });
  }

  private isApiActive(project: Project): boolean {
    const state = (project.state ?? '').toUpperCase();
    const status = (project.status ?? '').toUpperCase();
    return state === 'PUBLISHED' || status === 'ACTIVE' || status === 'PUBLISHED';
  }
}
