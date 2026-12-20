import { Component, EventEmitter, Input, OnChanges, Output, inject } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DestroyRef } from '@angular/core';
import {
  BOUNTY_VALIDATION,
  BountyApiError,
  BountyFormData,
  BuyerBounty,
} from '../../models/bounty.model';
import { BountyService } from '../../services/bounty.service';

@Component({
  selector: 'app-post-bounty-form',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './post-bounty-form.html',
  styleUrl: './post-bounty-form.css',
})
export class PostBountyForm implements OnChanges {
  @Input() mode: 'create' | 'edit' = 'create';
  @Input() bounty: BuyerBounty | null = null;
  @Output() saved = new EventEmitter<BuyerBounty>();
  @Output() closed = new EventEmitter<void>();
  @Output() conflict = new EventEmitter<void>();
  @Output() viewMine = new EventEmitter<void>();

  private readonly fb = inject(FormBuilder);
  private readonly service = inject(BountyService);
  private readonly destroyRef = inject(DestroyRef);

  isSending = false;
  success = false;
  formError = '';
  fieldErrors: Partial<Record<'title' | 'requirements' | 'rewardAmount', string>> = {};

  readonly form = this.fb.nonNullable.group({
    title: ['', [
      Validators.required,
      (control: AbstractControl): ValidationErrors | null =>
        this.lengthValidator(control, BOUNTY_VALIDATION.titleMin, BOUNTY_VALIDATION.titleMax),
    ]],
    requirements: ['', [
      Validators.required,
      (control: AbstractControl): ValidationErrors | null =>
        this.lengthValidator(
          control,
          BOUNTY_VALIDATION.requirementsMin,
          BOUNTY_VALIDATION.requirementsMax,
        ),
    ]],
    rewardAmount: [null as number | null, [
      Validators.required,
      (control: AbstractControl): ValidationErrors | null => {
        if (control.value === null || control.value === '') return null;
        const value = Number(control.value);
        if (!Number.isFinite(value)) return { rewardAmount: true };
        if (value < BOUNTY_VALIDATION.rewardMin || value > BOUNTY_VALIDATION.rewardMax) {
          return { rewardAmount: true };
        }
        const parts = String(control.value).split('.');
        if (parts[1]?.length > BOUNTY_VALIDATION.rewardDecimalPlaces) {
          return { rewardAmount: true };
        }
        return null;
      },
    ]],
  });

  ngOnChanges(): void {
    if (this.mode === 'edit' && this.bounty) {
      this.form.reset({
        title: this.bounty.title,
        requirements: this.bounty.requirements,
        rewardAmount: this.bounty.rewardAmount,
      });
    } else if (this.mode === 'create') {
      this.form.reset({ title: '', requirements: '', rewardAmount: null });
    }
  }

  titleError(): string {
    if (this.fieldErrors.title) return this.fieldErrors.title;
    const control = this.form.controls.title;
    if (control.hasError('required')) return 'Title is required';
    if (control.errors?.['length']) {
      const lengthError = control.errors['length'] as { short: boolean };
      return lengthError.short
        ? 'Title must be at least 5 characters'
        : 'Title must be no more than 255 characters';
    }
    return '';
  }

  requirementsError(): string {
    if (this.fieldErrors.requirements) return this.fieldErrors.requirements;
    const control = this.form.controls.requirements;
    if (control.hasError('required')) return 'Requirements are required';
    if (control.errors?.['length']) {
      const lengthError = control.errors['length'] as { short: boolean };
      return lengthError.short
        ? 'Requirements must be at least 20 characters'
        : 'Requirements must be no more than 5000 characters';
    }
    return '';
  }

  rewardError(): string {
    if (this.fieldErrors.rewardAmount) return this.fieldErrors.rewardAmount;
    const control = this.form.controls.rewardAmount;
    if (control.hasError('required')) return 'Suggested reward is required';
    if (control.hasError('rewardAmount')) {
      return 'Enter an amount from 1 to 1,000,000 with at most 2 decimal places';
    }
    return '';
  }

  submit(): void {
    this.form.markAllAsTouched();
    this.formError = '';
    this.fieldErrors = {};
    if (this.form.invalid) return;

    const raw = this.form.getRawValue();
    const data: BountyFormData = {
      title: raw.title.trim(),
      requirements: raw.requirements.trim(),
      rewardAmount: Number(raw.rewardAmount),
    };

    this.isSending = true;
    const request = this.mode === 'edit' && this.bounty
      ? this.service.updateBounty(this.bounty.id, data)
      : this.service.createBounty(data);

    request.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (bounty) => {
        this.isSending = false;
        if (this.mode === 'create') {
          this.viewMine.emit();
        } else {
          this.saved.emit(bounty);
        }
      },
      error: (error: BountyApiError) => {
        this.isSending = false;
        const status = error.status;
        if (status === 400) {
          this.fieldErrors = error.fieldErrors ?? {};
          this.formError = error.message || 'Please correct the highlighted fields.';
        } else if (status === 409) {
          this.formError =
            'This bounty has already been reviewed and can no longer be edited';
          this.conflict.emit();
        } else if (status === 401 || status === 403) {
          // TODO: handle 401 via the shared error handling when SCRUM-112 is done
          this.formError = 'You need to be logged in as a buyer';
        } else {
          this.formError = error.message || 'Could not save the bounty. Please try again.';
        }
      },
    });
  }

  close(): void {
    this.closed.emit();
  }

  private lengthValidator(
    control: AbstractControl,
    min: number,
    max: number,
  ): ValidationErrors | null {
    const length = String(control.value ?? '').trim().length;
    if (!length) return null;
    if (length < min) return { length: { short: true } };
    if (length > max) return { length: { short: false } };
    return null;
  }
}
