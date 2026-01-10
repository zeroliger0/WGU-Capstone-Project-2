import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { BookingService } from '../../services/booking.service';
import { BookingRequest, ServiceType, Occasion } from '../../models/booking.model';

@Component({
    selector: 'app-events',
    standalone: true,
    imports: [CommonModule, RouterLink, FormsModule],
    template: `
    <!-- Hero Section -->
    <section class="hero-section">
      <div class="container">
        <h1 class="display-4 fw-bold">Event Painting Sessions</h1>
        <p class="lead">Create unforgettable memories with guided painting experiences for any occasion</p>
      </div>
    </section>

    <!-- Event Types -->
    <section class="py-5 bg-light">
      <div class="container">
        <div class="text-center mb-5">
          <h2 class="display-5 fw-bold mb-3">Perfect for Any Occasion</h2>
          <p class="lead text-muted">From intimate gatherings to large celebrations, we bring the art studio to you</p>
        </div>

        <div class="row g-4">
          <div class="col-md-6 col-lg-3">
            <div class="card h-100">
              <img src="https://images.pexels.com/photos/1190298/pexels-photo-1190298.jpeg?auto=compress&cs=tinysrgb&w=500" 
                   class="card-img-top" style="height: 200px; object-fit: cover;" alt="Birthday Parties">
              <div class="card-body">
                <h5 class="card-title">Birthday Parties</h5>
                <p class="card-text">Celebrate with colorful painting sessions that create lasting memories</p>
                <ul class="list-unstyled small">
                  <li><i class="material-icons text-success me-1">check</i>Custom birthday themes</li>
                  <li><i class="material-icons text-success me-1">check</i>Age-appropriate activities</li>
                  <li><i class="material-icons text-success me-1">check</i>Take-home artwork</li>
                </ul>
              </div>
            </div>
          </div>
          <div class="col-md-6 col-lg-3">
            <div class="card h-100">
              <img src="https://images.pexels.com/photos/1024993/pexels-photo-1024993.jpeg?auto=compress&cs=tinysrgb&w=500" 
                   class="card-img-top" style="height: 200px; object-fit: cover;" alt="Wedding Events">
              <div class="card-body">
                <h5 class="card-title">Wedding Events</h5>
                <p class="card-text">Elegant painting experiences for bridal showers and wedding celebrations</p>
                <ul class="list-unstyled small">
                  <li><i class="material-icons text-success me-1">check</i>Romantic themes</li>
                  <li><i class="material-icons text-success me-1">check</i>Couple painting sessions</li>
                  <li><i class="material-icons text-success me-1">check</i>Wedding keepsakes</li>
                </ul>
              </div>
            </div>
          </div>
          <div class="col-md-6 col-lg-3">
            <div class="card h-100">
              <img src="https://images.pexels.com/photos/3184291/pexels-photo-3184291.jpeg?auto=compress&cs=tinysrgb&w=500" 
                   class="card-img-top" style="height: 200px; object-fit: cover;" alt="Corporate Events">
              <div class="card-body">
                <h5 class="card-title">Corporate Events</h5>
                <p class="card-text">Team building activities that inspire creativity and collaboration</p>
                <ul class="list-unstyled small">
                  <li><i class="material-icons text-success me-1">check</i>Team building focus</li>
                  <li><i class="material-icons text-success me-1">check</i>Professional setting</li>
                  <li><i class="material-icons text-success me-1">check</i>Group activities</li>
                </ul>
              </div>
            </div>
          </div>
          <div class="col-md-6 col-lg-3">
            <div class="card h-100">
              <img src="https://images.pexels.com/photos/1181406/pexels-photo-1181406.jpeg?auto=compress&cs=tinysrgb&w=500" 
                   class="card-img-top" style="height: 200px; object-fit: cover;" alt="Private Parties">
              <div class="card-body">
                <h5 class="card-title">Private Parties</h5>
                <p class="card-text">Intimate gatherings with personalized painting experiences</p>
                <ul class="list-unstyled small">
                  <li><i class="material-icons text-success me-1">check</i>Customized themes</li>
                  <li><i class="material-icons text-success me-1">check</i>Small group focus</li>
                  <li><i class="material-icons text-success me-1">check</i>Personal attention</li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Booking Form -->
    <section class="py-5 bg-light">
      <div class="container">
        <div class="row justify-content-center">
          <div class="col-lg-8">
            <div class="card shadow">
              <div class="card-body p-5">
                <div class="text-center mb-4">
                  <h2 class="fw-bold mb-3">Book Your Event</h2>
                  <p class="text-muted">Ready to create something beautiful? Fill out the form below!</p>
                </div>

                <form (ngSubmit)="onSubmit()" #bookingForm="ngForm">
                  <!-- Customer Information -->
                  <div class="row g-3 mb-4">
                    <div class="col-md-6">
                      <label for="customerName" class="form-label">Full Name *</label>
                      <input type="text" class="form-control" id="customerName" 
                             [(ngModel)]="booking.customerName" name="customerName" required
                             placeholder="Enter your full name">
                    </div>
                    <div class="col-md-6">
                      <label for="customerEmail" class="form-label">Email Address *</label>
                      <input type="email" class="form-control" id="customerEmail" 
                             [(ngModel)]="booking.customerEmail" name="customerEmail" required
                             placeholder="Enter your email">
                    </div>
                  </div>

                  <div class="mb-4">
                    <label for="customerPhone" class="form-label">Phone Number *</label>
                    <input type="tel" class="form-control" id="customerPhone" 
                           [(ngModel)]="booking.customerPhone" name="customerPhone" required
                           placeholder="Enter your phone number">
                  </div>

                  <!-- Event Details -->
                  <div class="row g-3 mb-4">
                    <div class="col-md-6">
                      <label for="serviceType" class="form-label">Service Type *</label>
                      <select class="form-select" id="serviceType" [(ngModel)]="booking.serviceType" name="serviceType" required
                              (change)="updatePriceEstimate()">
                        <option value="">Select service type</option>
                        <option [value]="type" *ngFor="let type of serviceTypes">{{ type | titlecase }}</option>
                      </select>
                    </div>
                    <div class="col-md-6">
                      <label for="occasion" class="form-label">Occasion *</label>
                      <select class="form-select" id="occasion" [(ngModel)]="booking.occasion" name="occasion" required>
                        <option value="">Select occasion</option>
                        <option [value]="type" *ngFor="let type of occasions">{{ type | titlecase }}</option>
                      </select>
                    </div>
                  </div>

                  <div class="row g-3 mb-4">
                    <div class="col-md-6">
                      <label for="eventDate" class="form-label">Event Date *</label>
                      <input type="date" class="form-control" id="eventDate" 
                             [(ngModel)]="booking.eventDate" name="eventDate" required
                             [min]="minDate">
                    </div>
                    <div class="col-md-6">
                      <label for="location" class="form-label">Event Location *</label>
                      <input type="text" class="form-control" id="location" 
                             [(ngModel)]="booking.location" name="location" required
                             placeholder="Enter event location">
                    </div>
                  </div>

                  <div class="mb-4">
                    <label for="guestCount" class="form-label">Number of Guests *</label>
                    <input type="number" class="form-control" id="guestCount" 
                           [(ngModel)]="booking.guestCount" name="guestCount" required
                           min="1" placeholder="Enter number of guests"
                           (input)="updatePriceEstimate()">
                  </div>

                  <!-- Special Requests -->
                  <div class="mb-4">
                    <label for="specialRequests" class="form-label">Special Requests (Optional)</label>
                    <textarea class="form-control" id="specialRequests" rows="4" 
                              [(ngModel)]="booking.specialRequests" name="specialRequests"
                              placeholder="Any special requests, themes, or additional information..."></textarea>
                  </div>

                  <!-- Painting Pricing -->
                  <div class="card bg-primary bg-opacity-10 border-primary mb-4" *ngIf="booking.serviceType === 'PAINTING' && estimatedPrice > 0" data-testid="painting-pricing">
                    <div class="card-body">
                      <h5 class="card-title text-center mb-3">Transparent Pricing</h5>
                      <div class="text-center mb-3">
                        <div class="display-6 fw-bold text-primary">\$200</div>
                        <div class="text-muted">Base Event Fee</div>
                      </div>
                      <div class="text-center mb-3">
                        <div class="h5">+ \$15</div>
                        <div class="text-muted">Per Guest</div>
                      </div>
                      <hr>
                      <div class="text-center mb-3">
                        <div class="h6">Estimated Total: <span class="text-primary fw-bold">\${{ estimatedPrice | number:'1.2-2' }}</span></div>
                        <small class="text-muted">({{ booking.guestCount || 0 }} guests)</small>
                      </div>
                      <div class="text-muted small">
                        Includes all supplies, setup, instruction, and cleanup
                      </div>
                    </div>
                  </div>

                  <!-- Calligraphy Pricing -->
                  <div class="card bg-primary bg-opacity-10 border-primary mb-4" *ngIf="booking.serviceType === 'CALLIGRAPHY' && estimatedPrice > 0" data-testid="calligraphy-pricing">
                    <div class="card-body">
                      <h5 class="card-title text-center mb-3">Transparent Pricing</h5>
                      <div class="text-center mb-3">
                        <div class="display-6 fw-bold text-primary">\$500</div>
                        <div class="text-muted">Base Event Fee</div>
                      </div>
                      <div class="text-center mb-3">
                        <div class="h6 text-muted">Duration: 2 hours</div>
                      </div>
                      <div class="text-muted small">
                        Includes all supplies, setup, instruction, and cleanup
                      </div>
                    </div>
                  </div>

                  <!-- Submit Button -->
                  <div class="d-grid">
                    <button type="submit" class="btn btn-primary btn-lg" [disabled]="!bookingForm.form.valid || submitting">
                      <span *ngIf="submitting" class="spinner-border spinner-border-sm me-2"></span>
                      <i class="material-icons me-2" *ngIf="!submitting">event</i>
                      {{ submitting ? 'Submitting...' : 'Submit Booking Request' }}
                    </button>
                  </div>
                </form>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  `,
    styles: [`
    .hero-section {
      background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
      color: white;
      padding: 80px 0;
      text-align: center;
    }
    
    .material-icons {
      font-size: 18px;
    }
  `]
})
export class EventsComponent implements OnInit {
    booking: BookingRequest = {
        customerName: '',
        customerEmail: '',
        customerPhone: '',
        serviceType: ServiceType.PAINTING,
        occasion: Occasion.BIRTHDAY,
        eventDate: new Date(),
        guestCount: 1,
        location: '',
        specialRequests: ''
    };

    serviceTypes = Object.values(ServiceType);
    occasions = Object.values(Occasion);
    estimatedPrice = 0;
    minDate = '';
    submitting = false;

    constructor(private bookingService: BookingService) {}

    ngOnInit(): void {
        // Set minimum date to today
        const today = new Date();
        this.minDate = today.toISOString().split('T')[0];
    }

    updatePriceEstimate(): void {
        if (this.booking.serviceType && this.booking.guestCount && this.booking.guestCount > 0) {
            this.estimatedPrice = this.bookingService.calculateEstimatedPrice(this.booking.serviceType, this.booking.guestCount);
        } else {
            this.estimatedPrice = 0;
        }
    }

    onSubmit(): void {
        if (this.submitting) return;

        this.submitting = true;
        this.bookingService.submitBooking(this.booking).subscribe({
            next: (response) => {
                console.log('Booking submitted successfully:', response);
                // Navigate to confirmation page or show success message
                this.submitting = false;
            },
            error: (error) => {
                console.error('Error submitting booking:', error);
                this.submitting = false;
            }
        });
    }
}