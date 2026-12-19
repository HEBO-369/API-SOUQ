import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SellerPayoutsPage } from './seller-payouts';

describe('SellerPayoutsPage', () => {
  let component: SellerPayoutsPage;
  let fixture: ComponentFixture<SellerPayoutsPage>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SellerPayoutsPage],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(SellerPayoutsPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});