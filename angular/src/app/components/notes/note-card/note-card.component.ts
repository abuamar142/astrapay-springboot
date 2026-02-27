import { Component, input, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { Note, UpdateNoteRequest } from '../../../interfaces/note.interface';

@Component({
    selector: 'app-note-card',
    standalone: true,
    imports: [FormsModule, DatePipe],
    templateUrl: './note-card.component.html'
})
export class NoteCardComponent {
    // Inputs
    note = input.required<Note>();

    // Outputs
    editNote = output<{ id: string; data: UpdateNoteRequest }>();
    deleteNote = output<string>();

    // State
    isEditing = signal(false);
    editForm = signal<UpdateNoteRequest>({ title: '', content: '' });
    isUpdating = signal(false);

    startEdit(): void {
        const currentNote = this.note();
        this.editForm.set({ title: currentNote.title, content: currentNote.content });
        this.isEditing.set(true);
    }

    cancelEdit(): void {
        this.isEditing.set(false);
        this.editForm.set({ title: '', content: '' });
    }

    updateField(field: 'title' | 'content', value: string): void {
        this.editForm.update(form => ({ ...form, [field]: value }));
    }

    saveEdit(): void {
        const form = this.editForm();
        if (!form.title.trim() || !form.content.trim()) {
            return;
        }
        this.editNote.emit({ id: this.note().id, data: form });
    }

    onDelete(): void {
        if (confirm('Apakah Anda yakin ingin menghapus catatan ini?')) {
            this.deleteNote.emit(this.note().id);
        }
    }

    setUpdating(value: boolean): void {
        this.isUpdating.set(value);
    }

    resetEdit(): void {
        this.isEditing.set(false);
        this.editForm.set({ title: '', content: '' });
        this.isUpdating.set(false);
    }
}
