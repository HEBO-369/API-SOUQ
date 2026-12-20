import { Component, computed, effect, inject, signal, untracked } from '@angular/core';
import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { extractError } from '../ErrorUtil';
import { TagKind, ProjectTag, Project } from '../model';
import { ProjectService } from '../ProjectService';
import { ProjectStore } from '../ProjectStore';

@Component({
  selector: 'app-hub-listing',
  standalone: true,
  imports: [ReactiveFormsModule, DatePipe],
  templateUrl: './hub.listing.html',
  styleUrl: './hub.listing.css',
})
export class HubListing {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(ProjectService);
  readonly store = inject(ProjectStore);

  readonly groups: { kind: TagKind; label: string }[] = [
    { kind: 'categories', label: 'Categories' },
    { kind: 'frameworks', label: 'Frameworks' },
    { kind: 'languages', label: 'Programming languages' },
  ];

  // No validation here: the backend validates everything and we show its answer.
  readonly form = this.fb.nonNullable.group({
    title: [''],
    shortDescription: [''],
    description: [''],
    slug: [''],
    externalBaseUrl: [''],
  });

  readonly saving = signal(false);
  readonly saved = signal(false);
  readonly saveError = signal<string | null>(null);

  readonly catalogs = signal<Record<TagKind, ProjectTag[]>>({
    categories: [],
    frameworks: [],
    languages: [],
  });
  /** What is currently chosen in each dropdown (a signal, so the Add button reacts). */
  readonly selected = signal<Record<TagKind, string>>({
    categories: '',
    frameworks: '',
    languages: '',
  });
  readonly tagBusy = signal(false);
  readonly tagError = signal<string | null>(null);

  readonly showBaseUrl = computed(
    () => (this.store.project()?.hostingType ?? '').toUpperCase() !== 'HOSTED',
  );
  private readonly projectId = computed(() => this.store.project()?.id);

  constructor() {
    // Fill the form when a project is loaded. Tracks only the id, so adding a tag
    // never wipes text the user is still typing.
    effect(() => {
      this.projectId();
      untracked(() => this.resetForm());
    });

    this.form.valueChanges.subscribe(() => this.saved.set(false));

    this.service.getCategories().subscribe({
      next: (l) => this.setCatalog('categories', l),
      error: (e: HttpErrorResponse) => this.tagError.set(extractError(e, 'Could not load categories.')),
    });
    this.service.getFrameworks().subscribe({
      next: (l) => this.setCatalog('frameworks', l),
      error: (e: HttpErrorResponse) => this.tagError.set(extractError(e, 'Could not load frameworks.')),
    });
    this.service.getLanguages().subscribe({
      next: (l) => this.setCatalog('languages', l),
      error: (e: HttpErrorResponse) => this.tagError.set(extractError(e, 'Could not load languages.')),
    });
  }

  // ---------- form ----------
  baseUrlInsecure(): boolean {
  const v = this.form.controls.externalBaseUrl.value.trim();
  // return !!v && !v.startsWith('https://');       ////////////////////////////////////////////////////////////////////////////
  return false;
}
readonly revealSecret = signal(false);
readonly copied = signal(false);

toggleSecret(): void {
  this.revealSecret.update((v) => !v);
}

async copySecret(value: string): Promise<void> {
  try {
    await navigator.clipboard.writeText(value);
    this.copied.set(true);
    setTimeout(() => this.copied.set(false), 1500);
  } catch {
    // clipboard blocked; the user can reveal and copy by hand
  }
}
  resetForm(): void {
    const p = this.store.project();
    if (!p) return;
    this.form.reset({
      title: p.title ?? '',
      shortDescription: p.shortDescription ?? '',
      description: p.description ?? '',
      slug: p.slug ?? '',
      externalBaseUrl: p.externalBaseUrl ?? '',
    });
    this.saveError.set(null);
    this.saved.set(false);
  }

  save(): void {
    const p = this.store.project();
    if (!p) return;
    const v = this.form.getRawValue();
    const payload: Project = {
      ...p,
      title: v.title,
      shortDescription: v.shortDescription,
      description: v.description,
      slug: v.slug,
      externalBaseUrl: this.showBaseUrl() ? v.externalBaseUrl : p.externalBaseUrl,
    };
    this.saving.set(true);
    this.saveError.set(null);
    this.service.updateProject(payload).subscribe({
      next: (updated) => {
        this.store.set({ ...payload, ...updated });
        this.resetForm();
        this.saving.set(false);
        this.saved.set(true);
      },
      error: (e: HttpErrorResponse) => {
        this.saving.set(false);
        this.saveError.set(extractError(e, 'Could not save your changes.'));
      },
    });
  }

  slugChanged(): boolean {
    const p = this.store.project();
    return !!p && this.form.controls.slug.value !== p.slug;
  }

  badge(p: Project): string {
    return (p.state ?? p.status ?? 'draft').toString();
  }

  // ---------- categories / frameworks / languages ----------
  private setCatalog(kind: TagKind, list: ProjectTag[]): void {
    this.catalogs.update((c) => ({ ...c, [kind]: list ?? [] }));
  }

  availableFor(kind: TagKind): ProjectTag[] {
    const taken = new Set((this.store.project()?.[kind] ?? []).map((t) => t.id));
    return this.catalogs()[kind].filter((t) => !taken.has(t.id));
  }

  pick(kind: TagKind, value: string): void {
    this.selected.update((s) => ({ ...s, [kind]: value }));
  }

  add(kind: TagKind): void {
    const p = this.store.project();
    const rawId = this.selected()[kind];
    const item = this.catalogs()[kind].find((t) => String(t.id) === rawId);
    if (!p || !item) return;
    const body: ProjectTag = { ...item, projectId: p.id };
    const call: Record<TagKind, Observable<ProjectTag>> = {
      categories: this.service.addCategory(body),
      frameworks: this.service.addFramework(body),
      languages: this.service.addLanguage(body),
    };
    this.tagBusy.set(true);
    this.tagError.set(null);
    call[kind].subscribe({
      next: (saved) => {
        const current = this.store.project()?.[kind] ?? [];
        this.store.patch({ [kind]: [...current, { ...body, ...(saved ?? {}) }] });
        this.pick(kind, '');
        this.tagBusy.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.tagBusy.set(false);
        this.tagError.set(extractError(e, 'Could not add this item.'));
      },
    });
  }

  remove(kind: TagKind, tag: ProjectTag): void {
    const p = this.store.project();
    if (!p) return;
    const body: ProjectTag = { ...tag, projectId: p.id };
    const call: Record<TagKind, Observable<void>> = {
      categories: this.service.removeCategory(body),
      frameworks: this.service.removeFramework(body),
      languages: this.service.removeLanguage(body),
    };
    this.tagBusy.set(true);
    this.tagError.set(null);
    call[kind].subscribe({
      next: () => {
        const current = this.store.project()?.[kind] ?? [];
        this.store.patch({ [kind]: current.filter((t) => t.id !== tag.id) });
        this.tagBusy.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.tagBusy.set(false);
        this.tagError.set(extractError(e, 'Could not remove this item.'));
      },
    });
  }
}