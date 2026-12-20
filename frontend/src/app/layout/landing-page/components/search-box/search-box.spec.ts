import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SearchBoxComponent } from './search-box';

describe('SearchBoxComponent', () => {
  let component: SearchBoxComponent;
  let fixture: ComponentFixture<SearchBoxComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SearchBoxComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SearchBoxComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should open the dropdown when typing, even for unmatched text', () => {
    component.onInput('zzz');
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.dropdown')).toBeTruthy();
    expect(component.options.length).toBeGreaterThan(0);
  });

  it('should close the dropdown when the input is cleared', () => {
    component.onInput('a');
    component.onInput('');
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.dropdown')).toBeFalsy();
  });
});
