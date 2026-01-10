export interface BookingRequest {
    id?: number;
    customerName: string;
    customerEmail: string;
    customerPhone: string;
    serviceType: ServiceType;
    occasion: Occasion;
    eventDate: Date;
    guestCount: number;
    location: string;
    specialRequests?: string;
    status?: BookingStatus;
    estimatedPrice?: number;
    createdAt?: Date;
    updatedAt?: Date;
}

export enum ServiceType {
    PAINTING = 'PAINTING',
    CALLIGRAPHY = 'CALLIGRAPHY'
}

export enum Occasion {
    BIRTHDAY = 'BIRTHDAY',
    WEDDING = 'WEDDING',
    CORPORATE = 'CORPORATE',
    PRIVATE = 'PRIVATE',
    OTHER = 'OTHER'
}

export enum BookingStatus {
    PENDING = 'PENDING',
    CONFIRMED = 'CONFIRMED',
    COMPLETED = 'COMPLETED',
    CANCELLED = 'CANCELLED'
}