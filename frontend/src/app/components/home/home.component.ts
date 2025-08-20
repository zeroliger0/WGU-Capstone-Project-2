import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
    selector: 'app-home',
    standalone: true,
    imports: [CommonModule],
    template: `
        <!-- Hero Section -->
        <section class="hero-section">
            <div class="container">
                <h1>Artspiration by Aqsa</h1>
                <p class="lead">Custom Arabic calligraphy and unforgettable event painting experiences that bring beauty and joy to your special moments</p>
                <div class="d-flex flex-column flex-sm-row gap-3 justify-content-center">
                    <a href="/gallery" class="btn btn-light btn-lg">
                        <i class="material-icons me-2">photo_library</i>View Gallery
                    </a>
                    <a href="/events" class="btn btn-outline-light btn-lg">
                        <i class="material-icons me-2">event</i>Book Event
                    </a>
                    <a href="/custom-request" class="btn btn-outline-light btn-lg">
                        <i class="material-icons me-2">brush</i>Request Custom Art
                    </a>
                </div>
            </div>
        </section>

        <!-- Features Section -->
        <section class="py-5 bg-light">
            <div class="container">
                <div class="text-center mb-5">
                    <h2 class="display-5 fw-bold mb-3">Why Choose Artspiration by Aqsa?</h2>
                    <p class="lead text-muted">We combine traditional artistry with modern creativity to deliver exceptional custom art and memorable experiences.</p>
                </div>

                <div class="row g-4">
                    <div class="col-md-6 col-lg-3 text-center">
                        <div class="feature-icon">
                            <i class="material-icons">brush</i>
                        </div>
                        <h5 class="fw-bold mb-3">Custom Arabic Calligraphy</h5>
                        <p class="text-muted">Beautiful, personalized Arabic calligraphy pieces crafted with traditional techniques and modern artistry.</p>
                    </div>
                    <div class="col-md-6 col-lg-3 text-center">
                        <div class="feature-icon">
                            <i class="material-icons">event</i>
                        </div>
                        <h5 class="fw-bold mb-3">Event Painting Sessions</h5>
                        <p class="text-muted">Memorable painting experiences for birthdays, weddings, corporate events, and special occasions.</p>
                    </div>
                    <div class="col-md-6 col-lg-3 text-center">
                        <div class="feature-icon">
                            <i class="material-icons">star</i>
                        </div>
                        <h5 class="fw-bold mb-3">Premium Quality</h5>
                        <p class="text-muted">Each piece is created with the finest materials and attention to detail, ensuring lasting beauty.</p>
                    </div>
                    <div class="col-md-6 col-lg-3 text-center">
                        <div class="feature-icon">
                            <i class="material-icons">people</i>
                        </div>
                        <h5 class="fw-bold mb-3">Personalized Service</h5>
                        <p class="text-muted">Work directly with our artist to create something truly unique that reflects your vision.</p>
                    </div>
                </div>
            </div>
        </section>

        <!-- Featured Products Section -->
        <section class="py-5">
            <div class="container">
                <div class="text-center mb-5">
                    <h2 class="display-5 fw-bold mb-3">Featured Artwork</h2>
                    <p class="lead text-muted">Discover our latest creations and most popular pieces</p>
                </div>

                <div class="row g-4">
                    <div class="col-md-6 col-lg-4" *ngFor="let product of featuredProducts">
                        <div class="card h-100">
                            <img [src]="product.imageUrl" [alt]="product.title" class="product-image">
                            <div class="card-body d-flex flex-column">
                                <div class="d-flex justify-content-between align-items-start mb-2">
                                    <h5 class="card-title">{{ product.title }}</h5>
                                    <span class="badge bg-primary">{{ product.category | titlecase }}</span>
                                </div>
                                <p class="card-text text-muted flex-grow-1">{{ product.description | slice:0:100 }}{{ product.description.length > 100 ? '...' : '' }}</p>
                                <div class="d-flex justify-content-between align-items-center mt-auto">
                                    <div class="h5 text-primary mb-0">\${{ product.price | number:'1.2-2' }}</div>
                                    <a [href]="'/product/' + product.id" class="btn btn-outline-primary">
                                        <i class="material-icons me-1">visibility</i>View Details
                                    </a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="text-center mt-5">
                    <a href="/gallery" class="btn btn-primary btn-lg">
                        <i class="material-icons me-2">photo_library</i>View All Artwork
                    </a>
                </div>
            </div>
        </section>

        <!-- CTA Section -->
        <section class="py-5 cta-section">
            <div class="container text-center">
                <h2 class="display-5 fw-bold mb-3">Ready to Create Something Beautiful?</h2>
                <p class="lead mb-4">Whether you're looking for custom artwork or planning a special event, we're here to bring your vision to life.</p>
                <div class="d-flex flex-column flex-sm-row gap-3 justify-content-center">
                    <a href="/gallery" class="btn btn-light btn-lg">
                        <i class="material-icons me-2">brush</i>Browse Artwork
                    </a>
                    <a href="/events" class="btn btn-outline-light btn-lg">
                        <i class="material-icons me-2">event</i>Book an Event
                    </a>
                    <a href="/custom-request" class="btn btn-outline-light btn-lg">
                        <i class="material-icons me-2">create</i>Request Custom Art
                    </a>
                </div>
            </div>
        </section>
    `,
    styles: [`
      .cta-section {
        background: linear-gradient(135deg, var(--primary-color), var(--secondary-color));
        color: white;
      }

      .hero-section {
        min-height: 60vh;
        display: flex;
        align-items: center;
      }

      @media (max-width: 768px) {
        .hero-section h1 {
          font-size: 2.5rem;
        }
      }
    `]
})
export class HomeComponent implements OnInit {
    featuredProducts: any[] = [
        {
            id: 1,
            title: 'Arabic Calligraphy - Bismillah',
            description: 'Beautiful hand-written Bismillah in traditional Arabic calligraphy style',
            price: 150.00,
            imageUrl: 'https://images.pexels.com/photos/4207707/pexels-photo-4207707.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'CALLIGRAPHY'
        },
        {
            id: 2,
            title: 'Custom Name Calligraphy',
            description: 'Personalized Arabic calligraphy of your name or chosen text',
            price: 120.00,
            imageUrl: 'https://images.pexels.com/photos/4207700/pexels-photo-4207700.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'CALLIGRAPHY'
        },
        {
            id: 3,
            title: 'Abstract Desert Painting',
            description: 'Vibrant abstract painting inspired by desert landscapes',
            price: 300.00,
            imageUrl: 'https://images.pexels.com/photos/1183992/pexels-photo-1183992.jpeg?auto=compress&cs=tinysrgb&w=500',
            category: 'PAINTING'
        }
    ];

    ngOnInit(): void {
        // Component initialization
    }
}