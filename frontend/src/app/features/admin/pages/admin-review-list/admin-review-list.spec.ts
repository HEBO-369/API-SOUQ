import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { AdminProjectSummary } from '../../model/AdminProjectSummary';
import { AdminReviewService } from '../../service/AdminReviewService';
import { AdminReviewList } from './admin-review-list';

describe('AdminReviewList', () => {
  let fixture: ComponentFixture<AdminReviewList>;
  let reviewService: jasmine.SpyObj<AdminReviewService>;

  beforeEach(async () => {
    reviewService = jasmine.createSpyObj<AdminReviewService>('AdminReviewService', ['getProjects']);
    await TestBed.configureTestingModule({
      imports: [AdminReviewList],
      providers: [
        provideRouter([]),
        { provide: AdminReviewService, useValue: reviewService },
      ],
    }).compileComponents();
  });

  it('renders project rows from the review service', () => {
    const project: AdminProjectSummary = {
      id: 5,
      title: 'Image Resizer API',
      slug: 'image-resizer-api',
      sellerName: 'Ahmed Mostafa',
      categories: ['Images'],
      hostingType: 'PLATFORM_HOSTED',
      state: 'PENDING_REVIEW',
      status: 'PENDING_REVIEW',
      thumbnailUrl: null,
      submittedAt: null,
    };
    reviewService.getProjects.and.returnValue(
      of({ content: [project], number: 0, size: 20, totalElements: 1, totalPages: 1 })
    );

    fixture = TestBed.createComponent(AdminReviewList);
    fixture.detectChanges();

    const root: HTMLElement = fixture.nativeElement;
    expect(root.querySelector('tbody tr')).not.toBeNull();
    expect(root.querySelector('.strong')?.textContent).toContain('Image Resizer API');
    expect(root.textContent).toContain('Ahmed Mostafa');
  });

  it('shows the empty state when no projects match the filter', () => {
    reviewService.getProjects.and.returnValue(
      of({ content: [], number: 0, size: 20, totalElements: 0, totalPages: 0 })
    );

    fixture = TestBed.createComponent(AdminReviewList);
    fixture.detectChanges();

    expect((fixture.nativeElement as HTMLElement).textContent).toContain(
      'No projects found for this status.'
    );
  });
});
