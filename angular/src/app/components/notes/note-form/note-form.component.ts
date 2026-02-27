import { Component, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CreateNoteRequest } from '../../../interfaces/note.interface';

@Component({
    selector: 'app-note-form',
    standalone: true,
    imports: [FormsModule],
    templateUrl: './note-form.component.html'
})
export class NoteFormComponent {
    // Outputs
    submitNote = output<CreateNoteRequest>();

    // State
    note = signal<CreateNoteRequest>({ title: '', content: '' });
    isSubmitting = signal(false);

    updateField(field: 'title' | 'content', value: string): void {
        this.note.update(n => ({ ...n, [field]: value }));
    }

    onSubmit(): void {
        const currentNote = this.note();
        if (!currentNote.title.trim() || !currentNote.content.trim()) {
            return;
        }
        this.submitNote.emit(currentNote);
    }

    reset(): void {
        this.note.set({ title: '', content: '' });
    }

    setSubmitting(value: boolean): void {
        this.isSubmitting.set(value);
    }
}
