import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PlansManagement } from './plans-management';

describe('PlansManagement', () => {
  let component: PlansManagement;
  let fixture: ComponentFixture<PlansManagement>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PlansManagement]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PlansManagement);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
