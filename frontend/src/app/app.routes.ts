import { Routes } from '@angular/router';

export const routes: Routes = [
    {
        path: '',
        loadComponent: () => import('./components/home/home.component').then(m => m.HomeComponent)
    },
    {
        path: 'gallery',
        loadComponent: () => import('./components/gallery/gallery.component').then(m => m.GalleryComponent)
    },
    {
        path: 'product/:id',
        loadComponent: () => import('./components/product-detail/product-detail.component').then(m => m.ProductDetailComponent)
    },
    {
        path: 'events',
        loadComponent: () => import('./components/events/events.component').then(m => m.EventsComponent)
    },
    {
        path: 'custom-request',
        loadComponent: () => import('./components/custom-request/custom-request.component').then(m => m.CustomRequestComponent)
    },
    {
        path: 'order/:productId',
        loadComponent: () => import('./components/order-form/order-form.component').then(m => m.OrderFormComponent)
    },
    {
        path: 'confirmation/:type/:id',
        loadComponent: () => import('./components/confirmation/confirmation.component').then(m => m.ConfirmationComponent)
    },
    {
        path: 'admin',
        loadChildren: () => import('./admin/admin.routes').then(m => m.adminRoutes)
    },
    {
        path: '**',
        redirectTo: ''
    }
];