import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { SellerStripeRefreshPage } from './seller-stripe-refresh';

describe('SellerStripeRefreshPage', () => {
  let component: SellerStripeRefreshPage;
  let fixture: ComponentFixture<SellerStripeRefreshPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SellerStripeRefreshPage],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(SellerStripeRefreshPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});