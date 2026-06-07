/**
 * history.js
 * Handles fetching and displaying the user's booking history.
 */

// Global auth state
let authState = {
    isLoggedIn: false,
    username: null
};

document.addEventListener('DOMContentLoaded', () => {
    // 1. Check login status
    checkAuthentication();
});

/**
 * Checks if the user is logged in.
 * If not, redirects to login.
 * If so, calls loadBookingHistory().
 */
async function checkAuthentication() {
    try {
        const response = await fetch('/api/auth/me');
        if (response.ok) {
            const user = await response.json();
            authState.isLoggedIn = true;
            authState.username = user.username;
            updateHeaderUI();
            // User is logged in, so load their history
            loadBookingHistory();
        } else {
            // User is not logged in, redirect to login
            window.location.href = '/login.html';
        }
    } catch (error) {
        // Network error, redirect to login
        window.location.href = '/login.html';
    }
}

/**
 * Updates the header links based on login state.
 */
function updateHeaderUI() {
    const loginLink = document.getElementById('login-link');
    const historyLink = document.getElementById('history-link');
    const userInfo = document.getElementById('user-info');
    const usernameDisplay = document.getElementById('username-display');

    if (authState.isLoggedIn) {
        loginLink.style.display = 'none';
        historyLink.style.display = 'block'; // Show "My Bookings"
        userInfo.style.display = 'block';
        usernameDisplay.textContent = authState.username;
    } else {
        loginLink.style.display = 'block';
        historyLink.style.display = 'none'; // Hide "My Bookings"
        userInfo.style.display = 'none';
    }
}

/**
 * Fetches booking history from the new API endpoint.
 */
async function loadBookingHistory() {
    const container = document.getElementById('history-container');
    const loadingMessage = document.getElementById('loading-message');

    try {
        const response = await fetch('/api/bookings/my-history');
        
        if (!response.ok) {
            throw new Error('Failed to fetch bookings.');
        }

        const bookings = await response.json();
        loadingMessage.remove();

        if (bookings.length === 0) {
            container.innerHTML = '<p>You have no bookings.</p>';
            return;
        }

        container.innerHTML = ''; // Clear container
        // Loop through bookings and create a card for each
        bookings.forEach(booking => {
            const card = document.createElement('div');
            card.className = 'booking-card'; // Use a new CSS class
            
            const bookingTime = new Date(booking.bookingTime).toLocaleString();

            card.innerHTML = `
                <h3>${booking.origin} ➔ ${booking.destination}</h3>
                <p><strong>Booking ID:</strong> ${booking.bookingId}</p>
                <p><strong>Flight:</strong> ${booking.flightNumber}</p>
                <p><strong>Passenger:</strong> ${booking.passengerName}</p>
                <p><strong>Booked On:</strong> ${bookingTime}</p>
                <p><strong>Transaction ID:</strong> ${booking.transactionId}</p>
                <p class="price">Price Paid: ₹${booking.totalPrice}</p>
            `;
            container.appendChild(card);
        });

    } catch (error) {
        console.error('Failed to load history:', error);
        loadingMessage.textContent = 'Failed to load booking history.';
        loadingMessage.style.color = 'red';
    }
}