import { ComponentFixture, TestBed } from '@angular/core/testing';

import {  CheckoutCancelPage} from './checkout-cancel';

describe('CheckoutCancelPage', () => {
  let component: CheckoutCancelPage;
  let fixture: ComponentFixture<CheckoutCancelPage  >;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CheckoutCancelPage]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CheckoutCancelPage );
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
