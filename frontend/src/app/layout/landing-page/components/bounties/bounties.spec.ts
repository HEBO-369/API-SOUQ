import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BountiesComponent } from './bounties';

describe('BountiesComponent', () => {
  let component: BountiesComponent;
  let fixture: ComponentFixture<BountiesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BountiesComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BountiesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
