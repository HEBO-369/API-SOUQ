import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UserProjectsList } from './user-projects-list';

describe('UserProjectsList', () => {
  let component: UserProjectsList;
  let fixture: ComponentFixture<UserProjectsList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserProjectsList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(UserProjectsList);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
