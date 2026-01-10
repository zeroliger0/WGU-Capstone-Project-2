import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Product, ProductSearchParams, PagedResponse } from '../models/product.model';

@Injectable({
    providedIn: 'root'
})
export class ProductService {
    private apiUrl = `${environment.apiUrl}/products`;

    constructor(private http: HttpClient) {}

    getAllProducts(): Observable<Product[]> {
        return this.http.get<Product[]>(this.apiUrl);
    }

    getProductById(id: number): Observable<Product> {
        return this.http.get<Product>(`${this.apiUrl}/${id}`);
    }

    getFeaturedProducts(): Observable<Product[]> {
        return this.http.get<Product[]>(`${this.apiUrl}/featured`);
    }

    searchProducts(params: ProductSearchParams): Observable<PagedResponse<Product>> {
        let httpParams = new HttpParams();

        if (params.query) httpParams = httpParams.set('query', params.query);
        if (params.category) httpParams = httpParams.set('category', params.category);
        if (params.minPrice !== undefined) httpParams = httpParams.set('minPrice', params.minPrice.toString());
        if (params.maxPrice !== undefined) httpParams = httpParams.set('maxPrice', params.maxPrice.toString());
        if (params.available !== undefined) httpParams = httpParams.set('available', params.available.toString());
        if (params.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
        if (params.size !== undefined) httpParams = httpParams.set('size', params.size.toString());

        return this.http.get<PagedResponse<Product>>(`${this.apiUrl}/search`, { params: httpParams });
    }

    getProductsByCategory(category: string): Observable<Product[]> {
        return this.http.get<Product[]>(`${this.apiUrl}/category/${category}`);
    }
}