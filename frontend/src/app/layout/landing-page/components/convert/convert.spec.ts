import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ConvertComponent } from './convert';

describe('ConvertComponent', () => {
  let component: ConvertComponent;
  let fixture: ComponentFixture<ConvertComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConvertComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ConvertComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
