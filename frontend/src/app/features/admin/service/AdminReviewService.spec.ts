import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { AdminProjectDetails } from '../model/AdminProjectDetails';
import { AdminReviewService } from './AdminReviewService';
import { environment } from '../../../../enviroments/enviroment';

describe('AdminReviewService', () => {
  let service: AdminReviewService;
  let httpMock: HttpTestingController;
  const baseUrl = `${environment.apiBaseUrl}/v1/admin/projects`;
  const project: AdminProjectDetails = {
    id: 5,
    title: 'Image Resizer API',
    description: null,
    shortDescription: null,
    hostingType: null,
    externalBaseUrl: null,
    slug: null,
    thumbnailUrl: null,
    state: 'PENDING_REVIEW',
    status: 'PENDING_REVIEW',
    submittedAt: null,
    publishedAt: null,
    seller: null,
    categories: [],
    plans: [],
    endpoints: [],
    media: [],
    review: null,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(AdminReviewService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('requests a sorted project page and normalizes Spring page metadata', () => {
    service.getProjects('PENDING_REVIEW', 0, 5).subscribe((page) => {
      expect(page.content).toEqual([]);
      expect(page.number).toBe(0);
      expect(page.size).toBe(5);
      expect(page.totalElements).toBe(0);
      expect(page.totalPages).toBe(0);
    });

    const request = httpMock.expectOne((req) => req.url === baseUrl);
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('status')).toBe('PENDING_REVIEW');
    expect(request.request.params.get('page')).toBe('0');
    expect(request.request.params.get('size')).toBe('5');
    expect(request.request.params.get('sort')).toBe('createdAt,asc');
    request.flush({ content: [], page: { size: 5, number: 0, totalElements: 0, totalPages: 0 } });
  });

  it('gets project details by ID', () => {
    service.getProject(5).subscribe((result) => expect(result).toEqual(project));

    const request = httpMock.expectOne(`${baseUrl}/5`);
    expect(request.request.method).toBe('GET');
    request.flush(project);
  });

  it('posts to approve a project', () => {
    service.approve(5).subscribe((result) => expect(result).toEqual(project));

    const request = httpMock.expectOne(`${baseUrl}/5/approve`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toBeNull();
    request.flush(project);
  });

  it('posts the rejection reason in the request body', () => {
    service.reject(5, 'Missing response schema').subscribe((result) => expect(result).toEqual(project));

    const request = httpMock.expectOne(`${baseUrl}/5/reject`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ reason: 'Missing response schema' });
    request.flush(project);
  });
});
