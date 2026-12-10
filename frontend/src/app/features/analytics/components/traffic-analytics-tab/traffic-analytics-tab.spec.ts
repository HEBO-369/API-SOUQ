import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TrafficAnalyticsTabComponent } from './traffic-analytics-tab';


describe('TrafficAnalyticsTab', () => {
  let component: TrafficAnalyticsTabComponent;
  let fixture: ComponentFixture<TrafficAnalyticsTabComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TrafficAnalyticsTabComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TrafficAnalyticsTabComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
