import { AfterViewInit, Component, ElementRef, OnInit, inject, input, output, viewChild } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { SubscriptionPlan } from '../../../models/subscription-plan';
import { PlanInput } from '../SubscriptionPlanService';

const positiveInteger = [Validators.required, Validators.min(1), Validators.max(2147483647),
  Validators.pattern(/^\d+$/)];

@Component({
  selector: 'app-plan-modal',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './plan.modal.html',
  styleUrl: './plan.modal.css',
})
export class PlanModal implements OnInit, AfterViewInit {
  readonly plan = input<SubscriptionPlan | null>(null);
  readonly saving = input(false);
  readonly errors = input<string[]>([]);
  readonly saved = output<PlanInput>();
  readonly cancelled = output<void>();
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');
  private readonly fb = inject(FormBuilder);
  readonly limits = [
    { key: 'requestLimit', label: 'Request limit' },
    { key: 'rateLimitPerMinute', label: 'Rate limit per minute' },
  ] as const;

  readonly form = this.fb.group({
    name: this.fb.nonNullable.control('', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(150)]),
    price: this.fb.control<number | null>(null, [Validators.required, Validators.max(9999999999.99),
      Validators.pattern(/^\d+(\.\d{1,2})?$/),
      control => control.value === 0 && this.plan()?.price === 0 ? null : Validators.min(5)(control)]),
    durationDays: this.fb.nonNullable.control(30, positiveInteger),
    requestLimit: this.fb.control<number | null>(null, positiveInteger),
    rateLimitPerMinute: this.fb.control<number | null>(null, positiveInteger),
    isActive: this.fb.nonNullable.control(true),
  });

  ngOnInit(): void {
    const plan = this.plan();
    if (!plan) return;
    this.form.patchValue(plan);
    for (const { key } of this.limits) {
      if (plan[key] === null) this.form.controls[key].disable();
    }
  }

  ngAfterViewInit(): void {
    this.dialog().nativeElement.showModal();
  }

  toggleLimit(key: 'requestLimit' | 'rateLimitPerMinute'): void {
    const control = this.form.controls[key];
    if (control.disabled) control.enable();
    else control.disable();
  }

  cancel(): void {
    if (this.saving()) return;
    this.dialog().nativeElement.close();
    this.cancelled.emit();
  }

  submit(): void {
    if (this.saving()) return;
    this.form.markAllAsTouched();
    const value = this.form.getRawValue();
    if (this.form.invalid || value.price === null) return;
    this.saved.emit({
      ...value,
      name: value.name.trim(),
      price: value.price,
      requestLimit: this.form.controls.requestLimit.disabled ? null : value.requestLimit,
      rateLimitPerMinute: this.form.controls.rateLimitPerMinute.disabled ? null : value.rateLimitPerMinute,
    });
  }
}
