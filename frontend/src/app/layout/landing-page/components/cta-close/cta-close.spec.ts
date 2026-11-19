import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CtaCloseComponent } from './cta-close';

describe('CtaCloseComponent', () => {
  let component: CtaCloseComponent;
  let fixture: ComponentFixture<CtaCloseComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CtaCloseComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CtaCloseComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
