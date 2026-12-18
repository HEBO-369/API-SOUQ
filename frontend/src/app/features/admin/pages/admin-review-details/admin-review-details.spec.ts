import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AdminProjectDetails } from '../../model/AdminProjectDetails';
import { AdminReviewService } from '../../service/AdminReviewService';
import { AdminReviewDetails } from './admin-review-details';

describe('AdminReviewDetails', () => {
  let fixture: ComponentFixture<AdminReviewDetails>;
  let reviewService: jasmine.SpyObj<AdminReviewService>;

  function projectWithState(state: string): AdminProjectDetails {
    return {
      id: 5,
      title: 'Image Resizer API',
      description: null,
      shortDescription: null,
      hostingType: null,
      externalBaseUrl: null,
      slug: 'image-resizer-api',
      thumbnailUrl: null,
      state,
      status: state,
      submittedAt: null,
      publishedAt: null,
      seller: null,
      categories: [],
      plans: [],
      endpoints: [],
      media: [],
      review: null,
    };
  }

  beforeEach(async () => {
    reviewService = jasmine.createSpyObj<AdminReviewService>(
      'AdminReviewService',
      ['getProject', 'approve', 'reject']
    );
    await TestBed.configureTestingModule({
      imports: [AdminReviewDetails],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { paramMap: convertToParamMap({ id: '5' }) } },
        },
        { provide: AdminReviewService, useValue: reviewService },
      ],
    }).compileComponents();
  });

  it('hides review actions when project state is not pending review', () => {
    reviewService.getProject.and.returnValue(of(projectWithState('PUBLISHED')));

    fixture = TestBed.createComponent(AdminReviewDetails);
    fixture.detectChanges();

    const root: HTMLElement = fixture.nativeElement;
    expect(root.querySelector('.review-actions')).toBeNull();
    expect(root.querySelector('button.approve')).toBeNull();
    expect(root.querySelector('button.reject')).toBeNull();
  });

  it('keeps rejection submission disabled for an empty reason', () => {
    reviewService.getProject.and.returnValue(of(projectWithState('PENDING_REVIEW')));

    fixture = TestBed.createComponent(AdminReviewDetails);
    fixture.detectChanges();

    const rejectButton = (fixture.nativeElement as HTMLElement).querySelector(
      '.review-actions button.reject'
    ) as HTMLButtonElement;
    rejectButton.click();
    fixture.detectChanges();

    const submitButton = (fixture.nativeElement as HTMLElement).querySelector(
      '.reject-dialog button.reject'
    ) as HTMLButtonElement;
    expect(submitButton.disabled).toBe(true);
    expect(reviewService.reject).not.toHaveBeenCalled();
  });
});
