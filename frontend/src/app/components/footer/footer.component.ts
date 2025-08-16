import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
    selector: 'app-footer',
    standalone: true,
    imports: [CommonModule, RouterLink],
    template: `
        <footer class="footer bg-dark text-white py-5 mt-5">
            <div class="container">
                <div class="row">
                    <div class="col-md-6">
                        <div class="d-flex align-items-center mb-3">
                            <i class="material-icons me-2">palette</i>
                            <div>
                                <div class="fw-bold">Artspiration by Aqsa</div>
                                <small>Custom Art & Events</small>
                            </div>
                        </div>
                        <p class="mb-3">Specializing in beautiful Arabic calligraphy and memorable event-based painting sessions. Creating unique art pieces that tell your story.</p>
                    </div>
                    <div class="col-md-3">
                        <h6 class="fw-bold mb-3">Quick Links</h6>
                        <ul class="list-unstyled">
                            <li><a routerLink="/gallery" class="text-light text-decoration-none">Gallery</a></li>
                            <li><a routerLink="/events" class="text-light text-decoration-none">Book Event</a></li>
                            <li><a routerLink="/admin" class="text-light text-decoration-none">Admin</a></li>
                        </ul>
                    </div>
                    <div class="col-md-3">
                        <h6 class="fw-bold mb-3">Contact</h6>
                        <div class="d-flex align-items-center mb-2">
                            <i class="material-icons me-2">email</i>
                            <span>info&#64;artspirationbyaqsa.com</span>
                        </div>
                        <div class="d-flex align-items-center mb-2">
                            <i class="material-icons me-2">phone</i>
                            <span>(555) 123-4567</span>
                        </div>
                        <div class="d-flex align-items-center">
                            <i class="material-icons me-2">location_on</i>
                            <span>Local Service Area</span>
                        </div>
                    </div>
                </div>
                <hr class="my-4">
                <div class="text-center">
                    <p class="mb-0">&copy; {{ currentYear }} Artspiration by Aqsa. All rights reserved.</p>
                </div>
            </div>
        </footer>
    `,
    styles: [`
      .footer {
        margin-top: auto;
      }

      .material-icons {
        font-size: 18px;
      }

      a:hover {
        color: var(--primary-color) !important;
      }
    `]
})
export class FooterComponent {
    currentYear = new Date().getFullYear();
}