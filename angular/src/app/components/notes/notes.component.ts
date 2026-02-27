import { Component, OnInit, OnDestroy, signal, computed, viewChild } from "@angular/core";
import { Subject, debounceTime, distinctUntilChanged, takeUntil } from "rxjs";
import { NoteService } from "../../services/note.service";
import { Note, CreateNoteRequest, UpdateNoteRequest, NotePaginationParams } from "../../interfaces/note.interface";
import { PageResponse } from "../../interfaces/page-response.interface";
import { NoteFormComponent } from "./note-form/note-form.component";
import { NoteCardComponent } from "./note-card/note-card.component";
import { NoteFilterComponent } from "./note-filter/note-filter.component";
import { NotePaginationComponent } from "./note-pagination/note-pagination.component";

@Component({
    selector: 'app-notes',
    standalone: true,
    imports: [NoteFormComponent, NoteCardComponent, NoteFilterComponent, NotePaginationComponent],
    templateUrl: './notes.component.html',
    styleUrl: './notes.component.css'
})
export class NotesComponent implements OnInit, OnDestroy {
    // Child component references
    noteForm = viewChild<NoteFormComponent>('noteForm');

    // State
    notes = signal<Note[]>([]);
    errorMessage = signal('');
    successMessage = signal('');
    isLoading = signal(false);

    // Pagination
    currentPage = signal(0);
    pageSize = signal(10);
    totalElements = signal(0);
    totalPages = signal(0);
    isFirst = signal(true);
    isLast = signal(true);

    // Search & Sort
    searchTerm = signal('');
    sortBy = signal<'createdAt' | 'updatedAt'>('createdAt');
    sortDirection = signal<'asc' | 'desc'>('desc');
    private readonly searchSubject = new Subject<string>();
    private readonly destroy$ = new Subject<void>();

    // Computed values
    hasNotes = computed(() => this.notes().length > 0);
    showPagination = computed(() => this.totalPages() > 1);

    constructor(private readonly noteService: NoteService) { }

    ngOnInit(): void {
        this.setupSearchDebounce();
        this.loadNotes();
    }

    ngOnDestroy(): void {
        this.destroy$.next();
        this.destroy$.complete();
    }

    private setupSearchDebounce(): void {
        this.searchSubject.pipe(
            debounceTime(500),
            distinctUntilChanged(),
            takeUntil(this.destroy$)
        ).subscribe(() => {
            this.currentPage.set(0);
            this.loadNotes();
        });
    }

    // Filter handlers
    onSearchChange(value: string): void {
        this.searchTerm.set(value);
        this.searchSubject.next(value);
    }

    onSortByChange(value: 'createdAt' | 'updatedAt'): void {
        this.sortBy.set(value);
        this.currentPage.set(0);
        this.loadNotes();
    }

    onSortDirectionChange(value: 'asc' | 'desc'): void {
        this.sortDirection.set(value);
        this.currentPage.set(0);
        this.loadNotes();
    }

    // API calls
    loadNotes(): void {
        this.isLoading.set(true);
        this.errorMessage.set('');

        const params: NotePaginationParams = {
            page: this.currentPage(),
            size: this.pageSize(),
            search: this.searchTerm() || undefined,
            sortBy: this.sortBy(),
            sortDirection: this.sortDirection()
        };

        this.noteService.getAllNotes(params).subscribe({
            next: (response) => {
                const pageData: PageResponse<Note> = response.data;
                this.notes.set(pageData?.content ?? []);
                this.totalElements.set(pageData?.totalElements ?? 0);
                this.totalPages.set(pageData?.totalPages ?? 0);
                this.isFirst.set(pageData?.first ?? true);
                this.isLast.set(pageData?.last ?? true);
                this.isLoading.set(false);
            },
            error: (err) => {
                this.errorMessage.set(this.extractErrorMessage(err, 'Gagal mengambil data notes'));
                this.isLoading.set(false);
                console.error(err);
            }
        });
    }

    // Pagination handlers
    onPageChange(page: number): void {
        if (page >= 0 && page < this.totalPages()) {
            this.currentPage.set(page);
            this.loadNotes();
        }
    }

    // CRUD handlers
    onCreateNote(note: CreateNoteRequest): void {
        if (!note.title.trim() || !note.content.trim()) {
            this.errorMessage.set('Title dan content tidak boleh kosong!');
            return;
        }

        const form = this.noteForm();
        form?.setSubmitting(true);
        this.errorMessage.set('');

        this.noteService.createNote(note).subscribe({
            next: () => {
                form?.reset();
                form?.setSubmitting(false);
                this.successMessage.set('Catatan berhasil ditambahkan!');
                this.currentPage.set(0);
                this.loadNotes();
                this.clearSuccessMessage();
            },
            error: (err) => {
                this.errorMessage.set(this.extractErrorMessage(err, 'Gagal menambahkan catatan'));
                form?.setSubmitting(false);
                console.error(err);
            }
        });
    }

    onEditNote(event: { id: string; data: UpdateNoteRequest }): void {
        if (!event.data.title.trim() || !event.data.content.trim()) {
            this.errorMessage.set('Title dan content tidak boleh kosong!');
            return;
        }

        this.errorMessage.set('');

        this.noteService.updateNote(event.id, event.data).subscribe({
            next: () => {
                this.successMessage.set('Catatan berhasil diperbarui!');
                this.loadNotes();
                this.clearSuccessMessage();
            },
            error: (err) => {
                this.errorMessage.set(this.extractErrorMessage(err, 'Gagal memperbarui catatan'));
                console.error(err);
            }
        });
    }

    onDeleteNote(id: string): void {
        this.noteService.deleteNote(id).subscribe({
            next: () => {
                this.successMessage.set('Catatan berhasil dihapus!');
                this.loadNotes();
                this.clearSuccessMessage();
            },
            error: (err) => {
                this.errorMessage.set(this.extractErrorMessage(err, 'Gagal menghapus catatan'));
                console.error(err);
            }
        });
    }

    private clearSuccessMessage(): void {
        setTimeout(() => this.successMessage.set(''), 3000);
    }

    private extractErrorMessage(err: any, defaultMessage: string): string {
        let message = err.error?.message ?? defaultMessage;
        if (err.error?.data && typeof err.error.data === 'object' && Object.keys(err.error.data).length > 0) {
            const validationErrors = Object.values(err.error.data).join(', ');
            message = `${message}: ${validationErrors}`;
        }
        return message;
    }
}