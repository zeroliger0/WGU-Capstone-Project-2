import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
    selector: 'app-header',
    standalone: true,
    imports: [CommonModule, RouterLink, RouterLinkActive],
    template: `
    <nav class="navbar navbar-expand-lg navbar-light bg-white shadow-sm">
      <div class="container">
        <a class="navbar-brand d-flex align-items-center" routerLink="/">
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
              <a class="nav-link" routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{exact: true}">
                <i class="material-icons me-1">home</i>Home
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" routerLink="/gallery" routerLinkActive="active">
                <i class="material-icons me-1">photo_library</i>Gallery
              </a>
            </li>
            <li class="nav-item">
              <a class="nav-link" routerLink="/events" routerLinkActive="active">
                <i class="material-icons me-1">event</i>Events
              </a>
            </li>
          </ul>
          
          <ul class="navbar-nav">
            <li class="nav-item">
              <a class="nav-link" routerLink="/admin" routerLinkActive="active">
                <i class="material-icons me-1">admin_panel_settings</i>Admin
              </a>
            </li>
          </ul>
        </div>
      </div>
    </nav>
  `,
    styles: [`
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
    
    .nav-link.active {
      color: var(--primary-color) !important;
      font-weight: 500;
    }
    
    .material-icons {
      font-size: 18px;
    }
  `]
})
export class HeaderComponent {}