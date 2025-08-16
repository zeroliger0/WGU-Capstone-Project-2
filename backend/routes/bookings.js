const express = require('express');
const { body, validationResult } = require('express-validator');
const db = require('../database/db');
const router = express.Router();

// Get all bookings
router.get('/', (req, res) => {
    const sql = 'SELECT * FROM booking_requests ORDER BY event_date ASC';

    db.all(sql, [], (err, rows) => {
        if (err) {
            console.error('Error fetching bookings:', err);
            return res.status(500).json({ error: 'Failed to fetch bookings' });
        }
        res.json(rows);
    });
});

// Get booking by ID
router.get('/:id', (req, res) => {
    const sql = 'SELECT * FROM booking_requests WHERE id = ?';

    db.get(sql, [req.params.id], (err, row) => {
        if (err) {
            console.error('Error fetching booking:', err);
            return res.status(500).json({ error: 'Failed to fetch booking' });
        }

        if (!row) {
            return res.status(404).json({ error: 'Booking not found' });
        }

        res.json(row);
    });
});

// Submit new booking
router.post('/submit', [
    body('customerName').notEmpty().withMessage('Customer name is required'),
    body('customerEmail').isEmail().withMessage('Valid email is required'),
    body('customerPhone').notEmpty().withMessage('Phone number is required'),
    body('eventType').isIn(['BIRTHDAY', 'WEDDING', 'CORPORATE', 'PRIVATE', 'OTHER']).withMessage('Invalid event type'),
    body('eventDate').isISO8601().withMessage('Valid event date is required'),
    body('guestCount').isInt({ min: 1 }).withMessage('Guest count must be at least 1'),
    body('location').notEmpty().withMessage('Location is required')
], (req, res) => {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
        return res.status(400).json({ errors: errors.array() });
    }

    const { customerName, customerEmail, customerPhone, eventType, eventDate, guestCount, location, specialRequests } = req.body;

    // Calculate estimated price
    const basePrice = 200;
    const pricePerGuest = 15;
    const estimatedPrice = basePrice + (guestCount * pricePerGuest);

    const sql = `
    INSERT INTO booking_requests (customer_name, customer_email, customer_phone, event_type, event_date, guest_count, location, special_requests, estimated_price)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
  `;

    db.run(sql, [customerName, customerEmail, customerPhone, eventType, eventDate, guestCount, location, specialRequests, estimatedPrice], function(err) {
        if (err) {
            console.error('Error creating booking:', err);
            return res.status(500).json({ error: 'Failed to create booking' });
        }

        // Return the created booking
        db.get('SELECT * FROM booking_requests WHERE id = ?', [this.lastID], (err, row) => {
            if (err) {
                console.error('Error fetching created booking:', err);
                return res.status(500).json({ error: 'Booking created but failed to fetch' });
            }
            res.status(201).json(row);
        });
    });
});

// Update booking status
router.put('/:id/status', [
    body('status').isIn(['PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED']).withMessage('Invalid status')
], (req, res) => {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
        return res.status(400).json({ errors: errors.array() });
    }

    const sql = 'UPDATE booking_requests SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?';

    db.run(sql, [req.body.status, req.params.id], function(err) {
        if (err) {
            console.error('Error updating booking status:', err);
            return res.status(500).json({ error: 'Failed to update booking status' });
        }

        if (this.changes === 0) {
            return res.status(404).json({ error: 'Booking not found' });
        }

        res.json({ message: 'Booking status updated successfully' });
    });
});

module.exports = router;