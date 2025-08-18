import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';

@Component({
    selector: 'app-confirmation',
    standalone: true,
    imports: [CommonModule, RouterLink],
    template: `
    <div class="container py-5">
      <div class="row justify-content-center">
        <div class="col-lg-8">
          <div class="card shadow">
            <div class="card-body p-5 text-center">
              <div class="text-success mb-4">
                <i class="material-icons display-1">check_circle</i>
              </div>
              
              <h1 class="display-5 fw-bold text-success mb-3">
                {{ getConfirmationTitle() }}
              </h1>
              
              <p class="lead text-muted mb-4">
                {{ getConfirmationMessage() }}
              </p>

              <!-- Confirmation Details -->
              <div class="card bg-light mb-4">
                <div class="card-body">
                  <h5 class="card-title">{{ getDetailsTitle() }} Details</h5>
                  <div class="row text-start">
                    <div class="col-md-6">
                      <p><strong>Reference ID:</strong> #{{ confirmationId }}</p>
                      <p><strong>Type:</strong> {{ getDetailsTitle() }}</p>
                      <p><strong>Status:</strong> <span class="badge bg-warning">Pending</span></p>
                    </div>
                    <div class="col-md-6">
                      <p><strong>Submitted:</strong> {{ submissionDate | date:'medium' }}</p>
                      <p><strong>Contact:</strong> {{ getContactTimeframe() }}</p>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Next Steps -->
              <div class="card mb-4">
                <div class="card-body">
                  <h5 class="card-title">What Happens Next?</h5>
                  <div class="row text-start">
                    <div class="col-md-6">
                      <div class="d-flex align-items-start mb-3">
                        <i class="material-icons text-primary me-3 mt-1">looks_one</i>
                        <div>
                          <h6 class="mb-1">{{ getStep1Title() }}</h6>
                          <small class="text-muted">{{ getStep1Description() }}</small>
                        </div>
                      </div>
                      <div class="d-flex align-items-start mb-3">
                        <i class="material-icons text-primary me-3 mt-1">looks_two</i>
                        <div>
                          <h6 class="mb-1">{{ getStep2Title() }}</h6>
                          <small class="text-muted">{{ getStep2Description() }}</small>
                        </div>
                      </div>
                    </div>
                    <div class="col-md-6">
                      <div class="d-flex align-items-start mb-3">
                        <i class="material-icons text-primary me-3 mt-1">looks_3</i>
                        <div>
                          <h6 class="mb-1">{{ getStep3Title() }}</h6>
                          <small class="text-muted">{{ getStep3Description() }}</small>
                        </div>
                      </div>
                      <div class="d-flex align-items-start mb-3">
                        <i class="material-icons text-primary me-3 mt-1">looks_4</i>
                        <div>
                          <h6 class="mb-1">{{ getStep4Title() }}</h6>
                          <small class="text-muted">{{ getStep4Description() }}</small>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>

              <!-- Action Buttons -->
              <div class="d-flex flex-column flex-sm-row gap-3 justify-content-center">
                <a routerLink="/custom-request" class="btn btn-primary" *ngIf="confirmationType === 'custom'">
                  <i class="material-icons me-2">brush</i>Request Another Custom Piece
                </a>
                <a routerLink="/gallery" class="btn btn-primary">
                  <i class="material-icons me-2">shopping_cart</i>Continue Shopping
                </a>
                <a routerLink="/events" class="btn btn-outline-primary">
                  <i class="material-icons me-2">event</i>Book an Event
                </a>
                <a routerLink="/" class="btn btn-outline-secondary">
                  <i class="material-icons me-2">home</i>Back to Home
                </a>
              </div>

              <!-- Contact Information -->
              <div class="card mt-4">
                <div class="card-body">
                  <h5 class="card-title">Questions? We're Here to Help</h5>
                  <div class="row">
                    <div class="col-md-4">
                      <div class="d-flex align-items-center justify-content-center">
                        <i class="material-icons text-primary me-2">email</i>
                        <div>
                          <strong>Email Us</strong>
                          <p class="mb-0 small">info&#64;artspirationbyaqsa.com</p>
                        </div>
                      </div>
                    </div>
                    <div class="col-md-4">
                      <div class="d-flex align-items-center justify-content-center">
                        <i class="material-icons text-primary me-2">phone</i>
                        <div>
                          <strong>Call Us</strong>
                          <p class="mb-0 small">(708) 864-0244</p>
                        </div>
                      </div>
                    </div>
                    <div class="col-md-4">
                      <div class="d-flex align-items-center justify-content-center">
                        <i class="material-icons text-primary me-2">schedule</i>
                        <div>
                          <strong>Response Time</strong>
                          <p class="mb-0 small">{{ getContactTimeframe() }}</p>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  `,
    styles: [`
    .material-icons {
      font-size: 18px;
    }
    
    .display-1 .material-icons {
      font-size: 4rem;
    }
  `]
})
export class ConfirmationComponent implements OnInit {
    confirmationType: string = 'order';
    confirmationId: string = '';
    submissionDate: Date = new Date();

    constructor(private route: ActivatedRoute) {}

    ngOnInit(): void {
        this.confirmationType = this.route.snapshot.paramMap.get('type') || 'order';
        this.confirmationId = this.route.snapshot.paramMap.get('id') || Math.random().toString(36).substr(2, 9).toUpperCase();
    }

    getConfirmationTitle(): string {
        switch (this.confirmationType) {
            case 'order': return 'Order Submitted!';
            case 'booking': return 'Booking Submitted!';
            case 'custom': return 'Custom Artwork Request Submitted!';
            default: return 'Request Submitted!';
        }
    }

    getConfirmationMessage(): string {
        switch (this.confirmationType) {
            case 'order':
                return 'Thank you for your order. We\'ll contact you within 24 hours to confirm your order details and arrange payment and shipping.';
            case 'booking':
                return 'Thank you for your booking request. We\'ll contact you within 24 hours to confirm your event details and finalize the arrangements.';
            case 'custom':
                return 'Thank you for reaching out to us with your custom artwork request. We will review your requirements and get back to you within 24-48 hours for further consultation and to provide a detailed quote.';
            default:
                return 'Thank you for your submission. We will get back to you soon.';
        }
    }

    getDetailsTitle(): string {
        switch (this.confirmationType) {
            case 'order': return 'Order';
            case 'booking': return 'Booking';
            case 'custom': return 'Custom Request';
            default: return 'Request';
        }
    }

    getContactTimeframe(): string {
        switch (this.confirmationType) {
            case 'custom': return 'Within 24-48 hours';
            default: return 'Within 24 hours';
        }
    }

    getStep1Title(): string {
        switch (this.confirmationType) {
            case 'custom': return 'Review & Analysis';
            default: return 'Confirmation Call';
        }
    }

    getStep1Description(): string {
        switch (this.confirmationType) {
            case 'custom': return 'We\'ll review your requirements and prepare a detailed consultation';
            default: return 'We\'ll contact you within 24 hours';
        }
    }

    getStep2Title(): string {
        switch (this.confirmationType) {
            case 'order': return 'Payment Processing';
            case 'booking': return 'Event Planning';
            case 'custom': return 'Consultation & Quote';
            default: return 'Planning';
        }
    }

    getStep2Description(): string {
        switch (this.confirmationType) {
            case 'order': return 'Secure payment arrangement';
            case 'booking': return 'Finalize themes and details';
            case 'custom': return 'Detailed discussion of your vision and formal quote';
            default: return 'Planning and preparation';
        }
    }

    getStep3Title(): string {
        switch (this.confirmationType) {
            case 'order': return 'Artwork Preparation';
            case 'booking': return 'Event Setup';
            case 'custom': return 'Creation Process';
            default: return 'Preparation';
        }
    }

    getStep3Description(): string {
        switch (this.confirmationType) {
            case 'order': return 'Careful packaging for shipping';
            case 'booking': return 'We arrive with all supplies';
            case 'custom': return 'Your custom artwork is carefully crafted';
            default: return 'Preparation and setup';
        }
    }

    getStep4Title(): string {
        switch (this.confirmationType) {
            case 'order': return 'Delivery';
            case 'booking': return 'Create & Enjoy';
            case 'custom': return 'Delivery & Completion';
            default: return 'Completion';
        }
    }

    getStep4Description(): string {
        switch (this.confirmationType) {
            case 'order': return 'Safe delivery to your address';
            case 'booking': return 'Guided painting session';
            case 'custom': return 'Careful packaging and delivery of your unique artwork';
            default: return 'Final delivery';
        }
    }
}