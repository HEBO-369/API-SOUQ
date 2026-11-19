import { DecimalPipe } from '@angular/common';
import { Component, DestroyRef, EventEmitter, Input, Output, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Bounty } from '../../models/bounty.model';
import { BountyService } from '../../services/bounty.service';

@Component({
  selector: 'app-apply-bounty',
  standalone: true,
  imports: [DecimalPipe, ReactiveFormsModule],
  templateUrl: './apply-bounty.html',
  styleUrl: './apply-bounty.css',
})
export class ApplyBounty {
  @Input({ required: true }) bounty!: Bounty;
  @Output() closed = new EventEmitter<void>();

  private readonly fb = inject(FormBuilder);
  private readonly service = inject(BountyService);
  private readonly destroyRef = inject(DestroyRef);

  isSending = false;
  success = false;
  errorMessage = '';

  readonly form = this.fb.nonNullable.group({
    codePayload: ['', [Validators.required, Validators.minLength(20)]],
  });

  codeError(): string {
    const control = this.form.controls.codePayload;
    if (control.hasError('required')) return 'Code or solution payload is required';
    if (control.hasError('minLength')) return 'Enter at least 20 characters';
    return '';
  }

  submit(): void {
    this.form.markAllAsTouched();
    this.errorMessage = '';
    if (this.form.invalid) return;

    this.isSending = true;
    this.service
      .submitBountySolution(this.bounty.id, this.form.getRawValue())
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.isSending = false;
          this.success = true;
        },
        error: () => {
          this.isSending = false;
          this.errorMessage = 'Could not submit your solution. Please try again.';
        },
      });
  }
}
