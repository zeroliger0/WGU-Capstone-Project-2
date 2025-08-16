import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
    selector: 'app-gallery',
    standalone: true,
    imports: [CommonModule, FormsModule],
    template: `
        <div class="container py-5">
            <!-- Page Header -->
            <div class="text-center mb-5">
                <h1 class="display-4 fw-bold mb-3">Art Gallery</h1>
                <p class="lead text-muted">Explore our collection of beautiful Arabic calligraphy, paintings, and custom artwork</p>
            </div>

            <!-- Search and Filters -->
            <div class="search-form">
                <div class="row g-3">
                    <div class="col-md-4">
                        <label for="query" class="form-label">Search Artwork</label>
                        <input type="text" class="form-control" id="query" [(ngModel)]="searchQuery"
                               placeholder="Search by title or description...">
                    </div>
                    <div class="col-md-2">
                        <label for="category" class="form-label">Category</label>
                        <select class="form-select" id="category" [(ngModel)]="selectedCategory">
                            <option value="">All Categories</option>
                            <option value="CALLIGRAPHY">Calligraphy</option>
                            <option value="PAINTING">Painting</option>
                            <option value="CUSTOM">Custom</option>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label for="minPrice" class="form-label">Min Price</label>
                        <input type="number" class="form-control" id="minPrice" [(ngModel)]="minPrice"
                               placeholder="$0" min="0" step="0.01">
                    </div>
                    <div class="col-md-2">
                        <label for="maxPrice" class="form-label">Max Price</label>
                        <input type="number" class="form-control" id="maxPrice" [(ngModel)]="maxPrice"
                               placeholder="$1000" min="0" step="0.01">
                    </div>
                    <div class="col-md-2">
                        <label for="available" class="form-label">Availability</label>
                        <select class="form-select" id="available" [(ngModel)]="availableOnly">
                            <option value="">All Items</option>
                            <option value="true">Available Only</option>
                            <option value="false">Unavailable Only</option>
                        </select>
                    </div>
                </div>
                <div class="row mt-3">
                    <div class="col-12">
                        <button type="button" class="btn btn-primary me-2" (click)="searchProducts()">
                            <i class="material-icons me-1">search</i>Search
                        </button>
                        <button type="button" class="btn btn-outline-secondary" (click)="clearFilters()">
                            <i class="material-icons me-1">refresh</i>Clear Filters
                        </button>
                    </div>
                </div>
            </div>

            <!-- Products Grid -->
            <div class="row g-4">
                <div class="col-md-6 col-lg-4 col-xl-3" *ngFor="let product of filteredProducts">
                    <div class="card h-100">
                        <div class="position-relative">
                            <img [src]="product.imageUrl" [alt]="product.title" class="product-image">
                            <div class="position-absolute top-0 end-0 m-2">
                                <span class="badge bg-primary">{{ product.category | titlecase }}</span>
                            </div>
                            <div *ngIf="!product.isAvailable" class="position-absolute top-50 start-50 translate-middle">
                                <span class="badge bg-danger fs-6">Sold Out</span>
                            </div>
                        </div>
                        <div class="card-body d-flex flex-column">
                            <h5 class="card-title">{{ product.title }}</h5>
                            <p class="card-text text-muted flex-grow-1">{{ product.description | slice:0:80 }}{{ product.description.length > 80 ? '...' : '' }}</p>

                            <div class="d-flex justify-content-between align-items-center mt-auto">
                                <div class="h5 text-primary mb-0">\${{ product.price | number:'1.2-2' }}</div>
                                <div class="btn-group">
                                    <a [href]="'/product/' + product.id" class="btn btn-outline-primary btn-sm">
                                        <i class="material-icons">visibility</i>
                                    </a>
                                    <a *ngIf="product.isAvailable" [href]="'/order/' + product.id" class="btn btn-primary btn-sm">
                                        <i class="material-icons">shopping_cart</i>
                                    </a>
                                    <button *ngIf="!product.isAvailable" class="btn btn-secondary btn-sm" disabled>
                                        <i class="material-icons">remove_shopping_cart</i>
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- No Results -->
            <div *ngIf="filteredProducts.length === 0" class="text-center py-5">
                <i class="material-icons display-1 text-muted mb-3">search_off</i>
                <h3 class="text-muted mb-3">No products found</h3>
                <p class="text-muted mb-4">No products match your search criteria</p>
                <button class="btn btn-primary" (click)="clearFilters()">
                    <i class="material-icons me-1">refresh</i>Show all products
                </button>
            </div>
        </div>
    `,
    styles: [`
      .search-form {
        background: white;
        padding: 20px;
        border-radius: 12px;
        box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
        margin-bottom: 30px;
      }

      .material-icons {
        font-size: 18px;
      }
    `]
})
export class GalleryComponent implements OnInit {
    searchQuery = '';
    selectedCategory = '';
    minPrice: number | null = null;
    maxPrice: number | null = null;
    availableOnly = '';

    allProducts = [
        {
            id: 1,
            title: 'Arabic Calligraphy - Bismillah',
            description: 'Beautiful hand-written Bismillah in traditional Arabic calligraphy style',
            price: 150.00,
            imageUrl: 'https://images.pexels.com/photos/4207707/pexels-photo-4207707.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'CALLIGRAPHY',
            isAvailable: true
        },
        {
            id: 2,
            title: 'Custom Name Calligraphy',
            description: 'Personalized Arabic calligraphy of your name or chosen text',
            price: 120.00,
            imageUrl: 'https://images.pexels.com/photos/4207700/pexels-photo-4207700.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'CALLIGRAPHY',
            isAvailable: true
        },
        {
            id: 3,
            title: 'Quranic Verse Art',
            description: 'Elegant Quranic verse in decorative calligraphy',
            price: 200.00,
            imageUrl: 'https://images.pexels.com/photos/4207709/pexels-photo-4207709.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'CALLIGRAPHY',
            isAvailable: true
        },
        {
            id: 4,
            title: 'Abstract Desert Painting',
            description: 'Vibrant abstract painting inspired by desert landscapes',
            price: 300.00,
            imageUrl: 'https://images.pexels.com/photos/1183992/pexels-photo-1183992.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'PAINTING',
            isAvailable: true
        },
        {
            id: 5,
            title: 'Floral Watercolor',
            description: 'Delicate watercolor painting of Middle Eastern flowers',
            price: 180.00,
            imageUrl: 'https://images.pexels.com/photos/1183986/pexels-photo-1183986.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'PAINTING',
            isAvailable: true
        },
        {
            id: 6,
            title: 'Custom Portrait Commission',
            description: 'Personalized portrait painting in your preferred style',
            price: 450.00,
            imageUrl: 'https://images.pexels.com/photos/1183989/pexels-photo-1183989.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'CUSTOM',
            isAvailable: true
        },
        {
            id: 7,
            title: 'Wedding Calligraphy Set',
            description: 'Custom wedding invitations and decorations in Arabic calligraphy',
            price: 350.00,
            imageUrl: 'https://images.pexels.com/photos/4207708/pexels-photo-4207708.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'CUSTOM',
            isAvailable: true
        },
        {
            id: 8,
            title: 'Geometric Pattern Art',
            description: 'Traditional Islamic geometric patterns in modern style',
            price: 220.00,
            imageUrl: 'https://images.pexels.com/photos/1183990/pexels-photo-1183990.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'PAINTING',
            isAvailable: false
        }
    ];

    filteredProducts = [...this.allProducts];

    ngOnInit(): void {
        this.searchProducts();
    }

    searchProducts(): void {
        this.filteredProducts = this.allProducts.filter(product => {
            // Search query filter
            if (this.searchQuery && !product.title.toLowerCase().includes(this.searchQuery.toLowerCase()) &&
                !product.description.toLowerCase().includes(this.searchQuery.toLowerCase())) {
                return false;
            }

            // Category filter
            if (this.selectedCategory && product.category !== this.selectedCategory) {
                return false;
            }

            // Price filters
            if (this.minPrice && product.price < this.minPrice) {
                return false;
            }
            if (this.maxPrice && product.price > this.maxPrice) {
                return false;
            }

            // Availability filter
            if (this.availableOnly === 'true' && !product.isAvailable) {
                return false;
            }
            if (this.availableOnly === 'false' && product.isAvailable) {
                return false;
            }

            return true;
        });
    }

    clearFilters(): void {
        this.searchQuery = '';
        this.selectedCategory = '';
        this.minPrice = null;
        this.maxPrice = null;
        this.availableOnly = '';
        this.searchProducts();
    }
}