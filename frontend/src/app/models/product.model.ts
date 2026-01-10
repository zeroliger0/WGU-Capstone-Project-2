export interface Product {
    id: number;
    title: string;
    description: string;
    price: number;
    imageUrl: string;
    category: ProductCategory;
    isAvailable: boolean;
    dimensions?: string;
    materials?: string;
    createdAt: Date;
    updatedAt: Date;
}

export enum ProductCategory {
    CALLIGRAPHY = 'CALLIGRAPHY',
    PAINTING = 'PAINTING',
    CUSTOM = 'CUSTOM'
}

export interface ProductSearchParams {
    query?: string;
    category?: ProductCategory;
    minPrice?: number;
    maxPrice?: number;
    available?: boolean;
    page?: number;
    size?: number;
}

export interface PagedResponse<T> {
    content: T[];
    totalElements: number;
    totalPages: number;
    size: number;
    number: number;
    first: boolean;
    last: boolean;
    hasNext: boolean;
    hasPrevious: boolean;
}