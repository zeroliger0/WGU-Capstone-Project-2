import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
    selector: 'app-admin-bookings',
    standalone: true,
    imports: [CommonModule],
    template: `
        <div class="container-fluid py-4">
            <h2>Booking Management</h2>
            <p>Manage event bookings here.</p>
            <div class="alert alert-info">
                <i class="material-icons me-2">info</i>
                This admin section is under development. Use the Spring Boot admin at <a href="http://localhost:8080/admin/dashboard" target="_blank">localhost:8080/admin</a> for full functionality.
            </div>
        </div>
    `
})
export class BookingsComponent {}