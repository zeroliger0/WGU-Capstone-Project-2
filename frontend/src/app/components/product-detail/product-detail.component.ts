import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ProductService } from '../../services/product.service';
import { Product } from '../../models/product.model';

@Component({
    selector: 'app-product-detail',
    standalone: true,
    imports: [CommonModule, RouterLink],
    template: `
    <div class="container py-5" *ngIf="product">
      <!-- Breadcrumb -->
      <nav aria-label="breadcrumb" class="mb-4">
        <ol class="breadcrumb">
          <li class="breadcrumb-item"><a routerLink="/">Home</a></li>
          <li class="breadcrumb-item"><a routerLink="/gallery">Gallery</a></li>
          <li class="breadcrumb-item active">{{ product.title }}</li>
        </ol>
      </nav>

      <div class="row g-5">
        <!-- Product Image -->
        <div class="col-lg-6">
          <div class="position-relative">
            <img [src]="product.imageUrl" [alt]="product.title" 
                 class="img-fluid rounded shadow-lg" style="width: 100%; height: 400px; object-fit: cover;">
            <div *ngIf="!product.isAvailable" 
                 class="position-absolute top-50 start-50 translate-middle bg-dark bg-opacity-75 text-white p-3 rounded">
              <h4 class="mb-0">Sold Out</h4>
            </div>
          </div>
        </div>

        <!-- Product Details -->
        <div class="col-lg-6">
          <div class="mb-3">
            <span class="badge bg-primary fs-6 mb-2">{{ product.category | titlecase }}</span>
          </div>
          
          <h1 class="display-5 fw-bold mb-3">{{ product.title }}</h1>
          
          <div class="mb-4">
            <h3>Description</h3>
            <p class="lead text-muted">{{ product.description }}</p>
          </div>

          <!-- Specifications -->
          <div class="mb-4" *ngIf="product.dimensions || product.materials">
            <h4>Specifications</h4>
            <div class="row">
              <div class="col-sm-6" *ngIf="product.dimensions">
                <div class="d-flex justify-content-between border-bottom py-2">
                  <span class="text-muted">Dimensions:</span>
                  <span class="fw-medium">{{ product.dimensions }}</span>
                </div>
              </div>
              <div class="col-sm-6" *ngIf="product.materials">
                <div class="d-flex justify-content-between border-bottom py-2">
                  <span class="text-muted">Materials:</span>
                  <span class="fw-medium">{{ product.materials }}</span>
                </div>
              </div>
            </div>
            <div class="d-flex justify-content-between border-bottom py-2">
              <span class="text-muted">Availability:</span>
              <span *ngIf="product.isAvailable" class="text-success fw-medium">
                <i class="material-icons me-1">check_circle</i>In Stock
              </span>
              <span *ngIf="!product.isAvailable" class="text-danger fw-medium">
                <i class="material-icons me-1">cancel</i>Out of Stock
              </span>
            </div>
          </div>

          <!-- Price and Actions -->
          <div class="border-top pt-4">
            <div class="d-flex align-items-center justify-content-between mb-4">
              <div class="display-4 text-primary fw-bold">\${{ product.price | number:'1.2-2' }}</div>
            </div>
            
            <div class="d-grid gap-2 d-md-flex">
              <a *ngIf="product.isAvailable" 
                 [routerLink]="['/order', product.id]" 
                 class="btn btn-primary btn-lg flex-fill">
                <i class="material-icons me-2">shopping_cart</i>Order Now
              </a>
              <button *ngIf="!product.isAvailable" 
                      class="btn btn-secondary btn-lg flex-fill" disabled>
                <i class="material-icons me-2">remove_shopping_cart</i>Out of Stock
              </button>
              <a routerLink="/gallery" class="btn btn-outline-primary btn-lg">
                <i class="material-icons me-2">arrow_back</i>Back to Gallery
              </a>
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
      <p>The product you're looking for doesn't exist.</p>
      <a routerLink="/gallery" class="btn btn-primary">Back to Gallery</a>
    </div>
  `,
    styles: [`
    .material-icons {
      font-size: 18px;
    }
  `]
})
export class ProductDetailComponent implements OnInit {
    product: Product | null = null;
    loading = true;

    constructor(
        private route: ActivatedRoute,
        private productService: ProductService
    ) {}

    ngOnInit(): void {
        const id = this.route.snapshot.paramMap.get('id');
        if (id) {
            this.loadProduct(+id);
        }
    }

    private loadProduct(id: number): void {
        this.productService.getProductById(id).subscribe({
            next: (product) => {
                this.product = product;
                this.loading = false;
            },
            error: (error) => {
                console.error('Error loading product:', error);
                this.loading = false;
            }
        });
    }
}