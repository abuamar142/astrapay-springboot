import { Component, input, output } from '@angular/core';
import { FormsModule } from '@angular/forms';

export interface FilterParams {
    search: string;
    sortBy: 'createdAt' | 'updatedAt';
    sortDirection: 'asc' | 'desc';
}

@Component({
    selector: 'app-note-filter',
    standalone: true,
    imports: [FormsModule],
    templateUrl: './note-filter.component.html'
})
export class NoteFilterComponent {
    // Inputs
    searchTerm = input('');
    sortBy = input<'createdAt' | 'updatedAt'>('createdAt');
    sortDirection = input<'asc' | 'desc'>('desc');

    // Outputs
    searchChange = output<string>();
    sortByChange = output<'createdAt' | 'updatedAt'>();
    sortDirectionChange = output<'asc' | 'desc'>();

    onSearchChange(value: string): void {
        this.searchChange.emit(value);
    }

    onSortByChange(value: string): void {
        this.sortByChange.emit(value as 'createdAt' | 'updatedAt');
    }

    onSortDirectionChange(value: string): void {
        this.sortDirectionChange.emit(value as 'asc' | 'desc');
    }
}
