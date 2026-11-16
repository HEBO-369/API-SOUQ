import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Bounty } from './bounty';

describe('Bounty', () => {
  let component: Bounty;
  let fixture: ComponentFixture<Bounty>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Bounty]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Bounty);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
