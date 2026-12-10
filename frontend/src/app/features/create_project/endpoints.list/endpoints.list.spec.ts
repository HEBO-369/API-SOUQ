import { ComponentFixture, TestBed } from '@angular/core/testing';

import { EndpointsList } from './endpoints.list';

describe('EndpointsList', () => {
  let component: EndpointsList;
  let fixture: ComponentFixture<EndpointsList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [EndpointsList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(EndpointsList);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
