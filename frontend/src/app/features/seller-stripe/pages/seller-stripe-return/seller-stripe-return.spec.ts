import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { SellerStripeReturnPage } from './seller-stripe-return';

describe('SellerStripeReturnPage', () => {
  let component: SellerStripeReturnPage;
  let fixture: ComponentFixture<SellerStripeReturnPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SellerStripeReturnPage],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(SellerStripeReturnPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});