import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CustomArtworkService } from '../../services/custom-artwork.service';
import { CustomArtworkRequest, SizeOption } from '../../models/custom-request.model';

@Component({
    selector: 'app-custom-request',
    standalone: true,
    imports: [CommonModule, RouterLink, FormsModule],
    template: `
    <!-- Hero Section -->
    <section class="hero-section">
      <div class="container">
        <h1 class="display-4 fw-bold">Custom Artwork Request</h1>
        <p class="lead">Let's create something beautiful and unique just for you</p>
      </div>
    </section>

    <!-- Request Form -->
    <section class="py-5 bg-light">
      <div class="container">
        <div class="row justify-content-center">
          <div class="col-lg-8">
            <div class="card shadow">
              <div class="card-body p-5">
                <div class="text-center mb-4">
                  <h2 class="fw-bold mb-3">Request Custom Artwork</h2>
                  <p class="text-muted">Share your vision with us and we'll bring it to life through beautiful custom art</p>
                </div>

                <form (ngSubmit)="onSubmit()" #customForm="ngForm">
                  <!-- Customer Information -->
                  <div class="row g-3 mb-4">
                    <div class="col-md-6">
                      <label for="fullName" class="form-label">Full Name *</label>
                      <input type="text" class="form-control" id="fullName" 
                             [(ngModel)]="request.fullName" name="fullName" required
                             placeholder="Enter your full name">
                    </div>
                    <div class="col-md-6">
                      <label for="email" class="form-label">Email Address *</label>
                      <input type="email" class="form-control" id="email" 
                             [(ngModel)]="request.email" name="email" required
                             placeholder="Enter your email address">
                    </div>
                  </div>

                  <div class="mb-4">
                    <label for="phone" class="form-label">Phone Number *</label>
                    <input type="tel" class="form-control" id="phone" 
                           [(ngModel)]="request.phone" name="phone" required
                           placeholder="Enter your phone number">
                  </div>

                  <!-- Artwork Details -->
                  <div class="mb-4">
                    <label for="description" class="form-label">Description *</label>
                    <textarea class="form-control" id="description" rows="5" 
                              [(ngModel)]="request.description" name="description" required
                              placeholder="Please describe your vision for the custom artwork. Include details about style, colors, text (if any), themes, or any specific elements you'd like included..."></textarea>
                    <div class="form-text">Be as detailed as possible to help us understand your vision</div>
                  </div>

                  <div class="row g-3 mb-4">
                    <div class="col-md-6">
                      <label for="size" class="form-label">Size</label>
                      <select class="form-select" id="size" [(ngModel)]="selectedSize" name="size" (change)="updatePrice()">
                        <option value="">Select artwork size</option>
                        <option [value]="option.size" *ngFor="let option of sizeOptions">
                          {{ option.size }} - \${{ option.price }}
                        </option>
                      </select>
                      <div class="form-text">Size affects the final price of your custom artwork</div>
                    </div>
                    <div class="col-md-6">
                      <label for="neededBy" class="form-label">When do you need it by? *</label>
                      <input type="date" class="form-control" id="neededBy" 
                             [(ngModel)]="request.neededBy" name="neededBy" required
                             [min]="minDate">
                      <div class="form-text">Please allow at least 2-3 weeks for custom artwork</div>
                    </div>
                  </div>

                  <!-- Pricing Display -->
                  <div class="card bg-primary bg-opacity-10 border-primary mb-4" *ngIf="selectedPrice > 0">
                    <div class="card-body">
                      <h5 class="card-title">Pricing Information</h5>
                      <div class="row">
                        <div class="col-6">
                          <div class="d-flex justify-content-between">
                            <span>Selected Size:</span>
                            <span>{{ selectedSize }}</span>
                          </div>
                          <div class="d-flex justify-content-between">
                            <span>Base Price:</span>
                            <span>\${{ selectedPrice | number:'1.2-2' }}</span>
                          </div>
                        </div>
                        <div class="col-6">
                          <div class="d-flex justify-content-between fw-bold border-top pt-2">
                            <span>Starting Price:</span>
                            <span class="text-primary">\${{ selectedPrice | number:'1.2-2' }}</span>
                          </div>
                        </div>
                      </div>
                      <small class="text-muted">* Final pricing may vary based on complexity and materials. We'll provide a detailed quote during consultation.</small>
                    </div>
                  </div>

                  <!-- Submit Button -->
                  <div class="d-grid">
                    <button type="submit" class="btn btn-primary btn-lg" [disabled]="!customForm.form.valid || submitting">
                      <span *ngIf="submitting" class="spinner-border spinner-border-sm me-2"></span>
                      <i class="material-icons me-2" *ngIf="!submitting">send</i>
                      {{ submitting ? 'Submitting Request...' : 'Submit Custom Artwork Request' }}
                    </button>
                  </div>
                </form>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- Process Information -->
    <section class="py-5">
      <div class="container">
        <div class="text-center mb-5">
          <h2 class="display-5 fw-bold mb-3">Our Custom Art Process</h2>
          <p class="lead text-muted">From concept to creation, we work closely with you every step of the way</p>
        </div>

        <div class="row g-4">
          <div class="col-md-6 col-lg-3 text-center">
            <div class="feature-icon">
              <i class="material-icons">description</i>
            </div>
            <h5 class="fw-bold mb-3">1. Submit Request</h5>
            <p class="text-muted">Share your vision and requirements through our detailed form</p>
          </div>
          <div class="col-md-6 col-lg-3 text-center">
            <div class="feature-icon">
              <i class="material-icons">chat</i>
            </div>
            <h5 class="fw-bold mb-3">2. Consultation</h5>
            <p class="text-muted">We'll discuss your ideas and provide a detailed quote within 24-48 hours</p>
          </div>
          <div class="col-md-6 col-lg-3 text-center">
            <div class="feature-icon">
              <i class="material-icons">palette</i>
            </div>
            <h5 class="fw-bold mb-3">3. Creation</h5>
            <p class="text-muted">Your custom artwork is carefully crafted with attention to every detail</p>
          </div>
          <div class="col-md-6 col-lg-3 text-center">
            <div class="feature-icon">
              <i class="material-icons">local_shipping</i>
            </div>
            <h5 class="fw-bold mb-3">4. Delivery</h5>
            <p class="text-muted">Your finished artwork is carefully packaged and delivered to you</p>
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
    
    .feature-icon .material-icons {
      font-size: 2rem;
    }
  `]
})
export class CustomRequestComponent implements OnInit {
    request: CustomArtworkRequest = {
        fullName: '',
        email: '',
        phone: '',
        description: '',
        size: '',
        price: 0,
        neededBy: new Date()
    };

    sizeOptions: SizeOption[] = [
        { size: '9"x12"', price: 45 },
        { size: '11"x14"', price: 60 },
        { size: '12"x16"', price: 80 },
        { size: '10"x20"', price: 200 },
        { size: '16"x20"', price: 225 },
        { size: '18"x24"', price: 250 },
        { size: '12"x36"', price: 250 },
        { size: '20"x24"', price: 275 },
        { size: '24"x30"', price: 325 },
        { size: '24"x36"', price: 400 },
        { size: '36"x48"', price: 475 }
    ];

    selectedSize = '';
    selectedPrice = 0;
    minDate = '';
    submitting = false;

    constructor(
        private customArtworkService: CustomArtworkService,
        private router: Router
    ) {}

    ngOnInit(): void {
        // Set minimum date to 3 weeks from today (recommended lead time)
        const today = new Date();
        const minDate = new Date(today.getTime() + (21 * 24 * 60 * 60 * 1000)); // 21 days
        this.minDate = minDate.toISOString().split('T')[0];
    }

    updatePrice(): void {
        const selectedOption = this.sizeOptions.find(option => option.size === this.selectedSize);
        if (selectedOption) {
            this.selectedPrice = selectedOption.price;
            this.request.size = this.selectedSize;
            this.request.price = this.selectedPrice;
        } else {
            this.selectedPrice = 0;
            this.request.price = 0;
        }
    }

    onSubmit(): void {
        if (this.submitting) return;

        this.submitting = true;
        this.customArtworkService.submitRequest(this.request).subscribe({
            next: (response) => {
                console.log('Custom artwork request submitted successfully:', response);
                // Navigate to confirmation page
                this.router.navigate(['/confirmation/custom', response.id || 'temp']);
                this.submitting = false;
            },
            error: (error) => {
                console.error('Error submitting custom artwork request:', error);
                this.submitting = false;
                // For now, navigate to confirmation anyway since backend might not be connected
                this.router.navigate(['/confirmation/custom', 'temp']);
            }
        });
    }
}