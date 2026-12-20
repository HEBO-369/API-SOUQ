import { TestBed } from '@angular/core/testing';
import { PlanModal } from './plan.modal';

describe('PlanModal', () => {
  const plan = { id: 5, apiId: 4, name: 'Pro', price: 15, durationDays: 30,
    requestLimit: 500, rateLimitPerMinute: null, isActive: false };

  function setup(edit = false) {
    const fixture = TestBed.createComponent(PlanModal);
    if (edit) fixture.componentRef.setInput('plan', plan);
    fixture.detectChanges();
    const modal = fixture.componentInstance;
    const saved = jasmine.createSpy('saved');
    modal.saved.subscribe(saved);
    return { fixture, modal, saved };
  }

  it('validates names, paid prices and integer limits before submitting', () => {
    const { fixture, modal, saved } = setup();
    modal.form.patchValue({ name: ' ', price: 4.99, durationDays: 0, requestLimit: 0, rateLimitPerMinute: 1.1 });
    modal.submit();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelectorAll('.err').length).toBe(5);
    expect(saved).not.toHaveBeenCalled();
    modal.form.controls.price.setValue(9.999);
    expect(modal.form.controls.price.invalid).toBeTrue();
  });

  it('creates a plan with explicit unlimited limits', () => {
    const { modal, saved } = setup();
    modal.form.patchValue({ name: ' Basic ', price: 5 });
    modal.toggleLimit('requestLimit');
    modal.toggleLimit('rateLimitPerMinute');
    modal.submit();
    expect(saved).toHaveBeenCalledOnceWith({ name: 'Basic', price: 5, durationDays: 30,
      requestLimit: null, rateLimitPerMinute: null, isActive: true });
  });

  it('prefills the selected plan, omits identifiers and blocks resubmission', () => {
    const { fixture, modal, saved } = setup(true);
    expect(modal.form.controls.rateLimitPerMinute.disabled).toBeTrue();
    expect(modal.form.controls.requestLimit.value).toBe(500);
    modal.form.controls.price.setValue(20);
    modal.submit();
    fixture.componentRef.setInput('saving', true);
    modal.submit();
    expect(saved).toHaveBeenCalledOnceWith({ name: 'Pro', price: 20, durationDays: 30,
      requestLimit: 500, rateLimitPerMinute: null, isActive: false });
  });

  it('cancels without submitting', () => {
    const { fixture, modal, saved } = setup();
    const cancelled = jasmine.createSpy();
    modal.cancelled.subscribe(cancelled);
    fixture.nativeElement.querySelector('.cancel').click();
    expect(saved).not.toHaveBeenCalled();
    expect(cancelled).toHaveBeenCalledTimes(1);
  });
});
