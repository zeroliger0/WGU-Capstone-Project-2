export interface CustomArtworkRequest {
    id?: number;
    fullName: string;
    email: string;
    phone: string;
    description: string;
    size: string;
    price: number;
    neededBy: Date;
    status?: CustomRequestStatus;
    createdAt?: Date;
    updatedAt?: Date;
}

export enum CustomRequestStatus {
    PENDING = 'PENDING',
    REVIEWING = 'REVIEWING',
    QUOTED = 'QUOTED',
    ACCEPTED = 'ACCEPTED',
    IN_PROGRESS = 'IN_PROGRESS',
    COMPLETED = 'COMPLETED',
    CANCELLED = 'CANCELLED'
}

export interface SizeOption {
    size: string;
    price: number;
}