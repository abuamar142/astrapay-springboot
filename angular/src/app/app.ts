import { Component, signal } from '@angular/core';
import { NotesComponent } from './components/notes/notes.component';

@Component({
  selector: 'app-root',
  imports: [NotesComponent],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly title = signal('angular');
}
