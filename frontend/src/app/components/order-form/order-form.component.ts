import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../../services/product.service';
import { OrderService } from '../../services/order.service';
import { Product } from '../../models/product.model';
import { Order } from '../../models/order.model';

@Component({
    selector: 'app-order-form',
    standalone: true,
    imports: [CommonModule, RouterLink, FormsModule],
    template: `
    <div class="container py-5" *ngIf="product">
      <!-- Breadcrumb -->
      <nav aria-label="breadcrumb" class="mb-4">
        <ol class="breadcrumb">
          <li class="breadcrumb-item"><a routerLink="/">Home</a></li>
          <li class="breadcrumb-item"><a routerLink="/gallery">Gallery</a></li>
          <li class="breadcrumb-item"><a [routerLink]="['/product', product.id]">{{ product.title }}</a></li>
          <li class="breadcrumb-item active">Order</li>
        </ol>
      </nav>

      <div class="row justify-content-center">
        <div class="col-lg-8">
          <div class="card shadow">
            <div class="card-body p-5">
              <div class="text-center mb-4">
                <h1 class="fw-bold mb-3">Place Your Order</h1>
                <p class="text-muted">Complete the form below to order this beautiful artwork</p>
              </div>

              <!-- Product Summary -->
              <div class="card bg-light mb-4">
                <div class="card-body">
                  <h5 class="card-title">Order Details</h5>
                  <div class="d-flex align-items-center">
                    <img [src]="product.imageUrl" [alt]="product.title" 
                         class="rounded me-3" style="width: 80px; height: 80px; object-fit: cover;">
                    <div>
                      <h6 class="mb-1">{{ product.title }}</h6>
                      <p class="text-muted mb-0">\${{ product.price | number:'1.2-2' }} each</p>
                    </div>
                  </div>
                </div>
              </div>

              <form (ngSubmit)="onSubmit()" #orderForm="ngForm">
                <!-- Customer Information -->
                <div class="row g-3 mb-4">
                  <div class="col-md-6">
                    <label for="customerName" class="form-label">Full Name *</label>
                    <input type="text" class="form-control" id="customerName" 
                           [(ngModel)]="order.customerName" name="customerName" required
                           placeholder="Enter your full name">
                  </div>
                  <div class="col-md-6">
                    <label for="customerEmail" class="form-label">Email Address *</label>
                    <input type="email" class="form-control" id="customerEmail" 
                           [(ngModel)]="order.customerEmail" name="customerEmail" required
                           placeholder="Enter your email">
                  </div>
                </div>

                <div class="row g-3 mb-4">
                  <div class="col-md-6">
                    <label for="customerPhone" class="form-label">Phone Number *</label>
                    <input type="tel" class="form-control" id="customerPhone" 
                           [(ngModel)]="order.customerPhone" name="customerPhone" required
                           placeholder="Enter your phone number">
                  </div>
                  <div class="col-md-6">
                    <label for="quantity" class="form-label">Quantity *</label>
                    <input type="number" class="form-control" id="quantity" 
                           [(ngModel)]="order.quantity" name="quantity" required
                           min="1" [value]="1" (input)="updateTotal()">
                  </div>
                </div>

                <!-- Shipping Address -->
                <div class="mb-4">
                  <label for="shippingAddress" class="form-label">Shipping Address *</label>
                  <textarea class="form-control" id="shippingAddress" rows="3" 
                            [(ngModel)]="order.shippingAddress" name="shippingAddress" required
                            placeholder="Enter your complete shipping address"></textarea>
                </div>

                <!-- Special Notes -->
                <div class="mb-4">
                  <label for="notes" class="form-label">Special Notes (Optional)</label>
                  <textarea class="form-control" id="notes" rows="3" 
                            [(ngModel)]="order.notes" name="notes"
                            placeholder="Any special instructions or requests..."></textarea>
                </div>

                <!-- Order Summary -->
                <div class="card bg-primary bg-opacity-10 border-primary mb-4">
                  <div class="card-body">
                    <h5 class="card-title">Order Summary</h5>
                    <div class="row">
                      <div class="col-6">
                        <div class="d-flex justify-content-between">
                          <span>Item Price:</span>
                          <span>\${{ product.price | number:'1.2-2' }}</span>
                        </div>
                        <div class="d-flex justify-content-between">
                          <span>Quantity:</span>
                          <span>{{ order.quantity || 1 }}</span>
                        </div>
                      </div>
                      <div class="col-6">
                        <div class="d-flex justify-content-between fw-bold border-top pt-2">
                          <span>Total:</span>
                          <span class="text-primary">\${{ totalAmount | number:'1.2-2' }}</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- Submit Button -->
                <div class="d-grid">
                  <button type="submit" class="btn btn-primary btn-lg" [disabled]="!orderForm.form.valid || submitting">
                    <span *ngIf="submitting" class="spinner-border spinner-border-sm me-2"></span>
                    <i class="material-icons me-2" *ngIf="!submitting">shopping_cart</i>
                    {{ submitting ? 'Placing Order...' : 'Place Order' }}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Loading State -->
    <div *ngIf="loading" class="loading-spinner">
      <div class="spinner-border text-primary" role="status">
        <span class="visually-hidden">Loading...</span>
      </div>
    </div>

    <!-- Error State -->
    <div *ngIf="!loading && !product" class="container py-5 text-center">
      <h2>Product Not Found</h2>
      <p>The product you're trying to order doesn't exist or is no longer available.</p>
      <a routerLink="/gallery" class="btn btn-primary">Back to Gallery</a>
    </div>
  `,
    styles: [`
    .material-icons {
      font-size: 18px;
    }
  `]
})
export class OrderFormComponent implements OnInit {
    product: Product | null = null;
    order: Order = {
        customerName: '',
        customerEmail: '',
        customerPhone: '',
        product: {} as Product,
        quantity: 1,
        totalAmount: 0,
        shippingAddress: '',
        notes: ''
    };

    loading = true;
    submitting = false;
    totalAmount = 0;

    constructor(
        private route: ActivatedRoute,
        private productService: ProductService,
        private orderService: OrderService
    ) {}

    ngOnInit(): void {
        const productId = this.route.snapshot.paramMap.get('productId');
        if (productId) {
            this.loadProduct(+productId);
        }
    }

    private loadProduct(id: number): void {
        this.productService.getProductById(id).subscribe({
            next: (product) => {
                if (product && product.isAvailable) {
                    this.product = product;
                    this.order.product = product;
                    this.updateTotal();
                }
                this.loading = false;
            },
            error: (error) => {
                console.error('Error loading product:', error);
                this.loading = false;
            }
        });
    }

    updateTotal(): void {
        if (this.product && this.order.quantity) {
            this.totalAmount = this.product.price * this.order.quantity;
            this.order.totalAmount = this.totalAmount;
        }
    }

    onSubmit(): void {
        if (this.submitting || !this.product) return;

        this.submitting = true;
        this.updateTotal();

        this.orderService.submitOrder(this.order).subscribe({
            next: (response) => {
                console.log('Order submitted successfully:', response);
                // Navigate to confirmation page or show success message
                this.submitting = false;
            },
            error: (error) => {
                console.error('Error submitting order:', error);
                this.submitting = false;
            }
        });
    }
}