import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RevenueAnalyticsTabComponent as RevenueAnalyticsTab } from './revenue-analytics-tab';

describe('RevenueAnalyticsTab', () => {
  let component: RevenueAnalyticsTab;
  let fixture: ComponentFixture<RevenueAnalyticsTab>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RevenueAnalyticsTab]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RevenueAnalyticsTab);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
