import { Product } from './product.model';

export interface Order {
    id?: number;
    customerName: string;
    customerEmail: string;
    customerPhone: string;
    product: Product;
    quantity: number;
    totalAmount: number;
    status?: OrderStatus;
    shippingAddress: string;
    notes?: string;
    createdAt?: Date;
    updatedAt?: Date;
}

export enum OrderStatus {
    PENDING = 'PENDING',
    CONFIRMED = 'CONFIRMED',
    SHIPPED = 'SHIPPED',
    DELIVERED = 'DELIVERED',
    CANCELLED = 'CANCELLED'
}