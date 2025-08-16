export interface BookingRequest {
    id?: number;
    customerName: string;
    customerEmail: string;
    customerPhone: string;
    eventType: EventType;
    eventDate: Date;
    guestCount: number;
    location: string;
    specialRequests?: string;
    status?: BookingStatus;
    estimatedPrice?: number;
    createdAt?: Date;
    updatedAt?: Date;
}

export enum EventType {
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