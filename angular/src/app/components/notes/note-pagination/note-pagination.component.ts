import { Component, input, output, computed } from '@angular/core';

@Component({
    selector: 'app-note-pagination',
    standalone: true,
    templateUrl: './note-pagination.component.html'
})
export class NotePaginationComponent {
    // Inputs
    currentPage = input.required<number>();
    totalPages = input.required<number>();
    isFirst = input(true);
    isLast = input(true);

    // Outputs
    pageChange = output<number>();

    // Computed
    displayPage = computed(() => this.currentPage() + 1);

    previousPage(): void {
        if (!this.isFirst()) {
            this.pageChange.emit(this.currentPage() - 1);
        }
    }

    nextPage(): void {
        if (!this.isLast()) {
            this.pageChange.emit(this.currentPage() + 1);
        }
    }
}
