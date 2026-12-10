import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HubListing } from './hub.listing';

describe('HubListing', () => {
  let component: HubListing;
  let fixture: ComponentFixture<HubListing>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HubListing]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HubListing);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
