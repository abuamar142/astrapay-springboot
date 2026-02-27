import { HttpClient, HttpParams } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { BaseResponse } from "../interfaces/base-response.interface";
import { Note, CreateNoteRequest, UpdateNoteRequest, NotePaginationParams } from "../interfaces/note.interface";
import { PageResponse } from "../interfaces/page-response.interface";

@Injectable({
    providedIn: 'root'
})
export class NoteService {
    private readonly baseUrl = 'http://localhost:8000/notes';
    private readonly http = inject(HttpClient);

    getAllNotes(params: NotePaginationParams = {}): Observable<BaseResponse<PageResponse<Note>>> {
        let httpParams = new HttpParams();
        
        if (params.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
        if (params.size !== undefined) httpParams = httpParams.set('size', params.size.toString());
        if (params.search) httpParams = httpParams.set('search', params.search);
        if (params.sortBy) httpParams = httpParams.set('sortBy', params.sortBy);
        if (params.sortDirection) httpParams = httpParams.set('sortDirection', params.sortDirection);
        
        return this.http.get<BaseResponse<PageResponse<Note>>>(this.baseUrl, { params: httpParams });
    }

    getNoteById(id: string): Observable<BaseResponse<Note>> {
        return this.http.get<BaseResponse<Note>>(`${this.baseUrl}/${id}`);
    }

    createNote(note: CreateNoteRequest): Observable<BaseResponse<Note>> {
        return this.http.post<BaseResponse<Note>>(this.baseUrl, note);
    }

    updateNote(id: string, note: UpdateNoteRequest): Observable<BaseResponse<Note>> {
        return this.http.put<BaseResponse<Note>>(`${this.baseUrl}/${id}`, note);
    }

    deleteNote(id: string): Observable<BaseResponse<void>> {
        return this.http.delete<BaseResponse<void>>(`${this.baseUrl}/${id}`);
    }
}