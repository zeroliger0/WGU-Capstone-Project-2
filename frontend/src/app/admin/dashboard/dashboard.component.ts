import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
    selector: 'app-admin-dashboard',
    standalone: true,
    imports: [CommonModule, RouterLink],
    template: `
    <div class="container-fluid py-4">
      <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
          <h1 class="h3 mb-0">Admin Dashboard</h1>
          <p class="text-muted">Welcome back! Here's an overview of your business.</p>
        </div>
        <div class="text-muted">
          <i class="material-icons me-1">today</i>
          <span>{{ currentDate | date:'MMMM dd, yyyy' }}</span>
        </div>
      </div>

      <!-- Stats Cards -->
      <div class="row g-4 mb-5">
        <div class="col-md-6 col-xl-3">
          <div class="card border-0 shadow-sm">
            <div class="card-body">
              <div class="d-flex align-items-center">
                <div class="flex-shrink-0">
                  <div class="bg-primary bg-opacity-10 p-3 rounded">
                    <i class="material-icons text-primary fs-4">inventory</i>
                  </div>
                </div>
                <div class="flex-grow-1 ms-3">
                  <div class="text-muted small">Total Products</div>
                  <div class="h4 mb-0">25</div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="col-md-6 col-xl-3">
          <div class="card border-0 shadow-sm">
            <div class="card-body">
              <div class="d-flex align-items-center">
                <div class="flex-shrink-0">
                  <div class="bg-success bg-opacity-10 p-3 rounded">
                    <i class="material-icons text-success fs-4">shopping_bag</i>
                  </div>
                </div>
                <div class="flex-grow-1 ms-3">
                  <div class="text-muted small">Total Orders</div>
                  <div class="h4 mb-0">142</div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="col-md-6 col-xl-3">
          <div class="card border-0 shadow-sm">
            <div class="card-body">
              <div class="d-flex align-items-center">
                <div class="flex-shrink-0">
                  <div class="bg-info bg-opacity-10 p-3 rounded">
                    <i class="material-icons text-info fs-4">event</i>
                  </div>
                </div>
                <div class="flex-grow-1 ms-3">
                  <div class="text-muted small">Total Bookings</div>
                  <div class="h4 mb-0">38</div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="col-md-6 col-xl-3">
          <div class="card border-0 shadow-sm">
            <div class="card-body">
              <div class="d-flex align-items-center">
                <div class="flex-shrink-0">
                  <div class="bg-warning bg-opacity-10 p-3 rounded">
                    <i class="material-icons text-warning fs-4">warning</i>
                  </div>
                </div>
                <div class="flex-grow-1 ms-3">
                  <div class="text-muted small">Pending Items</div>
                  <div class="h4 mb-0">7</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Quick Actions -->
      <div class="row g-4 mb-5">
        <div class="col-md-6 col-lg-3">
          <div class="card border-0 shadow-sm h-100">
            <div class="card-body text-center">
              <div class="bg-primary bg-opacity-10 p-3 rounded-circle d-inline-flex mb-3">
                <i class="material-icons text-primary fs-4">add</i>
              </div>
              <h5 class="card-title">Add New Product</h5>
              <p class="card-text text-muted">Add a new artwork to your catalog</p>
              <a routerLink="/admin/products" class="btn btn-primary">Add Product</a>
            </div>
          </div>
        </div>
        <div class="col-md-6 col-lg-3">
          <div class="card border-0 shadow-sm h-100">
            <div class="card-body text-center">
              <div class="bg-warning bg-opacity-10 p-3 rounded-circle d-inline-flex mb-3">
                <i class="material-icons text-warning fs-4">shopping_bag</i>
              </div>
              <h5 class="card-title">Pending Orders</h5>
              <p class="card-text text-muted">5 orders need attention</p>
              <a routerLink="/admin/orders" class="btn btn-warning">View Orders</a>
            </div>
          </div>
        </div>
        <div class="col-md-6 col-lg-3">
          <div class="card border-0 shadow-sm h-100">
            <div class="card-body text-center">
              <div class="bg-danger bg-opacity-10 p-3 rounded-circle d-inline-flex mb-3">
                <i class="material-icons text-danger fs-4">event</i>
              </div>
              <h5 class="card-title">Pending Bookings</h5>
              <p class="card-text text-muted">2 bookings need review</p>
              <a routerLink="/admin/bookings" class="btn btn-danger">View Bookings</a>
            </div>
          </div>
        </div>
        <div class="col-md-6 col-lg-3">
          <div class="card border-0 shadow-sm h-100">
            <div class="card-body text-center">
              <div class="bg-success bg-opacity-10 p-3 rounded-circle d-inline-flex mb-3">
                <i class="material-icons text-success fs-4">assessment</i>
              </div>
              <h5 class="card-title">Generate Reports</h5>
              <p class="card-text text-muted">View business analytics</p>
              <a routerLink="/admin/reports" class="btn btn-success">View Reports</a>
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
    
    .fs-4 .material-icons {
      font-size: 1.5rem;
    }
  `]
})
export class DashboardComponent {
    currentDate = new Date();
}