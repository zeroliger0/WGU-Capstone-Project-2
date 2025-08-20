import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { CustomArtworkRequest } from '../models/custom-request.model';

@Injectable({
    providedIn: 'root'
})
export class CustomArtworkService {
    private apiUrl = `${environment.apiUrl}/custom-requests`;

    constructor(private http: HttpClient) {}

    submitRequest(request: CustomArtworkRequest): Observable<CustomArtworkRequest> {
        return this.http.post<CustomArtworkRequest>(`${this.apiUrl}/submit`, request);
    }

    getRequestById(id: number): Observable<CustomArtworkRequest> {
        return this.http.get<CustomArtworkRequest>(`${this.apiUrl}/${id}`);
    }
}