import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { BookingRequest } from '../models/booking.model';

@Injectable({
    providedIn: 'root'
})
export class BookingService {
    private apiUrl = `${environment.apiUrl}/bookings`;

    constructor(private http: HttpClient) {}

    submitBooking(booking: BookingRequest): Observable<BookingRequest> {
        return this.http.post<BookingRequest>(`${this.apiUrl}/submit`, booking);
    }

    getBookingById(id: number): Observable<BookingRequest> {
        return this.http.get<BookingRequest>(`${this.apiUrl}/${id}`);
    }

    calculateEstimatedPrice(guestCount: number): number {
        const basePrice = 200;
        const pricePerGuest = 15;
        return basePrice + (guestCount * pricePerGuest);
    }
}