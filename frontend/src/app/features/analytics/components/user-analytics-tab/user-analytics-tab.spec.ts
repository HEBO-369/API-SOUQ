import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UserAnalyticsTabComponent as UserAnalyticsTab } from './user-analytics-tab';

describe('UserAnalyticsTab', () => {
  let component: UserAnalyticsTab;
  let fixture: ComponentFixture<UserAnalyticsTab>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserAnalyticsTab]
    })
    .compileComponents();

    fixture = TestBed.createComponent(UserAnalyticsTab);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
