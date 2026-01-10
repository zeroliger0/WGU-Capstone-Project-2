import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BookingRequest, ServiceType, Occasion, BookingStatus } from '../../models/booking.model';

@Component({
    selector: 'app-admin-bookings',
    standalone: true,
    imports: [CommonModule],
    template: `
        <div class="container-fluid py-4">
            <h2 class="mb-4">Booking Management</h2>
            
            <div class="card shadow" data-testid="bookings-table">
                <div class="card-header bg-primary text-white">
                    <h5 class="mb-0">Pending Bookings</h5>
                </div>
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table table-hover">
                            <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Customer Name</th>
                                    <th>Email</th>
                                    <th>Phone</th>
                                    <th>Service Type</th>
                                    <th>Occasion</th>
                                    <th>Event Date</th>
                                    <th>Guests</th>
                                    <th>Location</th>
                                    <th>Estimated Price</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr *ngFor="let booking of pendingBookings">
                                    <td>{{ booking.id }}</td>
                                    <td>{{ booking.customerName }}</td>
                                    <td>{{ booking.customerEmail }}</td>
                                    <td>{{ booking.customerPhone }}</td>
                                    <td>
                                        <span class="badge bg-info">{{ booking.serviceType | titlecase }}</span>
                                    </td>
                                    <td>
                                        <span class="badge bg-secondary">{{ booking.occasion | titlecase }}</span>
                                    </td>
                                    <td>{{ booking.eventDate | date:'short' }}</td>
                                    <td>{{ booking.guestCount }}</td>
                                    <td>{{ booking.location }}</td>
                                    <td>\${{ booking.estimatedPrice | number:'1.2-2' }}</td>
                                    <td>
                                        <span class="badge bg-warning">{{ booking.status | titlecase }}</span>
                                    </td>
                                    <td>
                                        <button class="btn btn-sm btn-primary me-1">View</button>
                                        <button class="btn btn-sm btn-success">Approve</button>
                                    </td>
                                </tr>
                                <tr *ngIf="pendingBookings.length === 0">
                                    <td colspan="12" class="text-center text-muted">
                                        <i class="material-icons me-2">info</i>
                                        No pending bookings found
                                    </td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <div class="alert alert-info mt-4">
                <i class="material-icons me-2">info</i>
                This is a frontend display. For full backend functionality, use the Spring Boot admin at <a href="http://localhost:8080/admin/dashboard" target="_blank">localhost:8080/admin</a>.
            </div>
        </div>
    `,
    styles: [`
        .table {
            font-size: 0.9rem;
        }
        
        .badge {
            font-size: 0.75rem;
            padding: 0.35em 0.65em;
        }
    `]
})
export class BookingsComponent implements OnInit {
    pendingBookings: BookingRequest[] = [
        // Sample data for demonstration
        {
            id: 1,
            customerName: 'Sarah Johnson',
            customerEmail: 'sarah.j@example.com',
            customerPhone: '555-0123',
            serviceType: ServiceType.PAINTING,
            occasion: Occasion.BIRTHDAY,
            eventDate: new Date('2024-03-15'),
            guestCount: 15,
            location: '123 Main St, Springfield',
            specialRequests: 'Birthday theme with unicorns',
            status: BookingStatus.PENDING,
            estimatedPrice: 425.00,
            createdAt: new Date()
        },
        {
            id: 2,
            customerName: 'Michael Chen',
            customerEmail: 'mchen@example.com',
            customerPhone: '555-0456',
            serviceType: ServiceType.CALLIGRAPHY,
            occasion: Occasion.WEDDING,
            eventDate: new Date('2024-04-20'),
            guestCount: 30,
            location: 'Grand Hotel Ballroom',
            specialRequests: 'Wedding calligraphy demonstration',
            status: BookingStatus.PENDING,
            estimatedPrice: 500.00,
            createdAt: new Date()
        }
    ];

    ngOnInit(): void {
        // In a real application, this would fetch data from the backend
    }
}