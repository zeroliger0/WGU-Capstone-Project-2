import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
    selector: 'app-root',
    standalone: true,
    imports: [RouterOutlet],
    template: `
        <div class="app-container">
            <nav class="navbar navbar-expand-lg navbar-light bg-white shadow-sm">
                <div class="container">
                    <a class="navbar-brand d-flex align-items-center" href="/">
                        <i class="material-icons me-2">palette</i>
                        <div>
                            <div class="fw-bold">Artspiration by Aqsa</div>
                            <small class="text-muted">Custom Art & Events</small>
                        </div>
                    </a>

                    <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarNav">
                        <span class="navbar-toggler-icon"></span>
                    </button>

                    <div class="collapse navbar-collapse" id="navbarNav">
                        <ul class="navbar-nav me-auto">
                            <li class="nav-item">
                                <a class="nav-link" href="/">
                                    <i class="material-icons me-1">home</i>Home
                                </a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="/gallery">
                                    <i class="material-icons me-1">photo_library</i>Gallery
                                </a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="/events">
                                    <i class="material-icons me-1">event</i>Events
                                </a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link" href="/custom-request">
                                    <i class="material-icons me-1">brush</i>Custom Art
                                </a>
                            </li>
                        </ul>

                        <ul class="navbar-nav">
                            <li class="nav-item">
                                <a class="nav-link" href="/admin">
                                    <i class="material-icons me-1">admin_panel_settings</i>Admin
                                </a>
                            </li>
                        </ul>
                    </div>
                </div>
            </nav>

            <main>
                <router-outlet></router-outlet>
            </main>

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
                            <p class="mb-3">Specializing in beautiful Arabic calligraphy and memorable event-based painting sessions.</p>
                        </div>
                        <div class="col-md-3">
                            <h6 class="fw-bold mb-3">Quick Links</h6>
                            <ul class="list-unstyled">
                                <li><a href="/gallery" class="text-light text-decoration-none">Gallery</a></li>
                                <li><a href="/events" class="text-light text-decoration-none">Book Event</a></li>
                                <li><a href="/custom-request" class="text-light text-decoration-none">Custom Art</a></li>
                                <li><a href="/admin" class="text-light text-decoration-none">Admin</a></li>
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
                                <span>(708) 864-0244</span>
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
        </div>
    `,
    styles: [`
      .app-container {
        min-height: 100vh;
        display: flex;
        flex-direction: column;
      }

      main {
        flex: 1;
      }

      .navbar-brand {
        color: var(--primary-color) !important;
        text-decoration: none;
      }

      .nav-link {
        display: flex;
        align-items: center;
        transition: color 0.3s ease;
      }

      .nav-link:hover {
        color: var(--primary-color) !important;
      }

      .material-icons {
        font-size: 18px;
      }

      .footer {
        margin-top: auto;
      }
    `]
})
export class AppComponent {
    currentYear = new Date().getFullYear();
    title = 'Artspiration by Aqsa';
}