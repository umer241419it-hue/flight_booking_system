/**
 * Main application JavaScript
 * Handles auth, flight loading, and the 3-step booking modal.
 */

// Global variable to hold auth status
let authState = {
    isLoggedIn: false,
    username: null
};

// Global object to hold booking data between modal steps
let globalBookingData = {};

// --- Entry Point ---
document.addEventListener('DOMContentLoaded', () => {
    checkAuthentication();
    loadFlights();
    setupModal();
});

/**
 * 1. AUTHENTICATION
 */
async function checkAuthentication() {
    try {
        const response = await fetch('/api/auth/me');
        if (response.ok) {
            const user = await response.json();
            authState.isLoggedIn = true;
            authState.username = user.username;
        } else {
            authState.isLoggedIn = false;
        }
    } catch (error) {
        authState.isLoggedIn = false;
    }
    updateHeaderUI();
}

function updateHeaderUI() {
    const loginLink = document.getElementById('login-link');
    const historyLink = document.getElementById('history-link'); // <-- Get new history link
    const userInfo = document.getElementById('user-info');
    const usernameDisplay = document.getElementById('username-display');

    if (authState.isLoggedIn) {
        loginLink.style.display = 'none';
        historyLink.style.display = 'block'; // <-- Show history link
        userInfo.style.display = 'block';
        usernameDisplay.textContent = authState.username;
    } else {
        loginLink.style.display = 'block';
        historyLink.style.display = 'none'; // <-- Hide history link
        userInfo.style.display = 'none';
    }
}

/**
 * 2. FLIGHT LOADING
 */
async function loadFlights() {
    const flightsContainer = document.getElementById('flights-container');
    const loadingMessage = document.getElementById('loading-message');

    try {
        const response = await fetch('/api/flights');
        if (!response.ok) throw new Error(`HTTP error! status: ${response.status}`);
        
        const flights = await response.json();
        loadingMessage.remove();

        if (flights.length === 0) {
            flightsContainer.innerHTML = '<p>No flights available at this time.</p>';
            return;
        }

        flightsContainer.innerHTML = ''; 
        flights.forEach(flight => {
            const card = createFlightCard(flight);
            flightsContainer.appendChild(card);
        });
        
        addBookingButtonListeners();

    } catch (error) {
        console.error('Failed to load flights:', error);
        loadingMessage.textContent = 'Failed to load flights. Please try again later.';
        loadingMessage.style.color = 'red';
    }
}

function createFlightCard(flight) {
    const card = document.createElement('div');
    card.className = 'flight-card';
    card.id = `flight-${flight.id}`; 

    const departure = new Date(flight.departureTime).toLocaleString();
    const arrival = new Date(flight.arrivalTime).toLocaleString();

    card.innerHTML = `
        <div class="flight-card-content">
            <h3>${flight.origin} ➔ ${flight.destination}</h3>
            <p><strong>Flight:</strong> ${flight.flightNumber}</p>
            <p><strong>Departs:</strong> ${departure}</p>
            <p><strong>Arrives:</strong> ${arrival}</p>
            <p>
                <strong>Available Seats:</strong> 
                <span class="available-seats">${flight.availableSeats}</span>
            </p>
            <p class="price">₹${flight.price}</p> 
        </div>
        <button 
            class="book-button" 
            data-flight-id="${flight.id}" 
            data-flight-info="${flight.flightNumber}: ${flight.origin} to ${flight.destination}"
            data-flight-price="${flight.price}"
        >
            Book Now
        </button>
    `;
    return card;
}

/**
 * 3. BOOKING MODAL LOGIC (UPDATED for 3 steps)
 */

function setupModal() {
    // Modal containers
    const modalOverlay = document.getElementById('booking-modal-overlay');
    const modalClose = document.querySelector('.modal-close');
    
    // Modal steps
    const step1 = document.getElementById('step-1-details');
    const step2 = document.getElementById('step-2-upi-payment');
    const step3 = document.getElementById('step-3-confirmation');
    
    // Forms
    const step1Form = document.getElementById('step1-form');
    const step3Form = document.getElementById('step3-form');
    
    // Buttons
    const step2BackBtn = document.getElementById('step2-back-btn');
    const paymentCompleteBtn = document.getElementById('payment-complete-btn');
    const step3BackBtn = document.getElementById('step3-back-btn');
    
    // --- Event Listeners ---
    
    // Close modal
    modalClose.onclick = () => modalOverlay.style.display = 'none';
    modalOverlay.onclick = (e) => {
        if (e.target === modalOverlay) modalOverlay.style.display = 'none';
    };

    // Step 1: Submit passenger details
    step1Form.onsubmit = (e) => {
        e.preventDefault();
        
        // 1. Save passenger data to global object
        globalBookingData.passengerName = step1Form.passengerName.value;
        globalBookingData.passengerEmail = step1Form.passengerEmail.value;
        globalBookingData.passengerMobile = step1Form.passengerMobile.value;
        globalBookingData.passengerPassport = step1Form.passengerPassport.value;

        // 2. Generate UPI QR Code
        const price = document.getElementById('modal-flight-price').value;
        const upiString = `upi://pay?pa=anonymous1975@axl&pn=FlightBooker&am=${price}&tn=FlightBooking`;
        
        new QRious({
            element: document.getElementById('upi-qr-code-canvas'),
            value: upiString,
            size: 200
        });
        document.getElementById('upi-price-display').textContent = price;
        
        // 3. Go to step 2
        step1.style.display = 'none';
        step2.style.display = 'block';
    };

    // Step 2: "Proceed" after scanning QR code
    paymentCompleteBtn.onclick = () => {
        // 1. Generate a random booking ID
        const randomId = Math.random().toString(36).substring(2, 8).toUpperCase();
        globalBookingData.bookingId = `FLT-${randomId}`;
        
        // 2. Set the read-only booking ID field
        document.getElementById('modal-booking-id').value = globalBookingData.bookingId;
        document.getElementById('modal-transaction-id').value = ''; // Clear field

        // 3. Go to step 3
        step2.style.display = 'none';
        step3.style.display = 'block';
    };

    // Step 3: Final confirmation
    step3Form.onsubmit = (e) => {
        e.preventDefault();
        
        // 1. Get transaction ID
        globalBookingData.transactionId = document.getElementById('modal-transaction-id').value;
        
        // 2. Send ALL data to the backend
        handleFinalBooking(globalBookingData);
    };

    // --- Back Buttons ---
    step2BackBtn.onclick = () => {
        step2.style.display = 'none';
        step1.style.display = 'block';
    };
    
    step3BackBtn.onclick = () => {
        step3.style.display = 'none';
        step2.style.display = 'block';
    };
}

function addBookingButtonListeners() {
    document.querySelectorAll('.book-button[data-flight-id]').forEach(button => {
        button.onclick = () => {
            if (!authState.isLoggedIn) {
                window.location.href = '/login.html';
                return;
            }
            
            // Clear any old booking data
            globalBookingData = {};

            // Get data from the clicked button
            globalBookingData.flightId = button.dataset.flightId;
            const flightInfo = button.dataset.flightInfo;
            const flightPrice = button.dataset.flightPrice;
            
            // Populate modal
            document.getElementById('modal-flight-id').value = globalBookingData.flightId;
            document.getElementById('modal-flight-price').value = flightPrice;
            document.getElementById('modal-flight-info').textContent = flightInfo;
            
            // Reset modal to first step
            document.getElementById('step1-form').reset();
            document.getElementById('step-1-details').style.display = 'block';
            document.getElementById('step-2-upi-payment').style.display = 'none';
            document.getElementById('step-3-confirmation').style.display = 'none';

            // Show the modal
            document.getElementById('booking-modal-overlay').style.display = 'flex';
        };
    });
}

/**
 * 4. API CALL - FINAL BOOKING
 * Called when Step 3 is submitted.
 */
async function handleFinalBooking(bookingData) {
    // Hide modal
    document.getElementById('booking-modal-overlay').style.display = 'none';

    try {
        const response = await fetch('/api/bookings', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            // Send the complete booking object
            body: JSON.stringify(bookingData)
        });

        if (response.ok) {
            const booking = await response.json();
            showMessage(`Booking Successful! Your ID is ${booking.bookingId}.`, 'success');
            
            // Update seats on the card
            const card = document.getElementById(`flight-${bookingData.flightId}`);
            const seatsSpan = card.querySelector('.available-seats');
            const newSeatCount = parseInt(seatsSpan.textContent) - 1;
            seatsSpan.textContent = newSeatCount;
            if (newSeatCount <= 0) {
                card.querySelector('.book-button').textContent = 'Sold Out';
                card.querySelector('.book-button').disabled = true;
            }
        } else {
            const error = await response.json();
            showMessage(`Booking Failed: ${error.error || 'Please try again.'}`, 'error');
        }
    } catch (err) {
        console.error('Booking failed:', err);
        showMessage('Booking Failed: A network error occurred.', 'error');
    }
}

/**
 * 5. UTILITY - MESSAGE BOX
 */
function showMessage(message, type = 'success') {
    const messageBox = document.getElementById('message-box');
    messageBox.textContent = message;
    messageBox.className = type; // 'success' or 'error'
    messageBox.style.display = 'block';

    setTimeout(() => {
        messageBox.style.display = 'none';
    }, 5000);
}