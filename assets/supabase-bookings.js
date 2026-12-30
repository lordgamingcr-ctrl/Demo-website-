(function () {
  'use strict';

  var SUPABASE_PROJECT_ID = 'cdhltybodaraquefwwgs';
  var SUPABASE_URL = 'https://' + SUPABASE_PROJECT_ID + '.supabase.co';
  var SUPABASE_PUBLISHABLE_KEY = 'sb_publishable_OcmmgNPtpksyz8jcxekleA_UcQyFaob';

  function baseHeaders(extra) {
    var headers = {
      'apikey': SUPABASE_PUBLISHABLE_KEY,
      'Content-Type': 'application/json'
    };
    if (extra) {
      Object.keys(extra).forEach(function (k) {
        headers[k] = extra[k];
      });
    }
    return headers;
  }

  function parseErrorResponse(res, fallbackMsg) {
    return res.text().then(function (raw) {
      var parsed = null;
      try { parsed = raw ? JSON.parse(raw) : null; } catch (_) {}
      var code = parsed && (parsed.code || parsed.error_code) ? String(parsed.code || parsed.error_code) : '';
      var msg = parsed && (parsed.message || parsed.error || parsed.details) ? String(parsed.message || parsed.error || parsed.details) : '';

      if (res.status === 404 || code === 'PGRST205' || code === '42P01') {
        return new Error('Supabase table not found. Please run supabase_bookings_setup.sql in your Supabase SQL Editor first.');
      }
      if (res.status === 401 || res.status === 403 || code === '42501') {
        return new Error('Supabase blocked this save (RLS policy). Run the policy statements in supabase_bookings_setup.sql in your Supabase SQL Editor.');
      }
      return new Error(msg || fallbackMsg || ('Supabase request failed (' + res.status + ').'));
    });
  }

  function toBookingRow(booking) {
    return {
      booking_code: booking.bookingCode,
      user_id: booking.userId || null,
      room_id: booking.roomId,
      room_name: booking.roomName,
      guest_name: booking.guestName,
      guest_email: booking.guestEmail,
      guest_phone: booking.guestPhone,
      check_in: booking.checkIn,
      check_out: booking.checkOut,
      nights: Number(booking.nights) || 1,
      adults: Number(booking.adults) || 1,
      children: Number(booking.children) || 0,
      price_per_night: Number(booking.pricePerNight) || 0,
      total_amount: Number(booking.totalAmount) || 0,
      special_requests: booking.specialRequests || '',
      booking_status: booking.bookingStatus || 'Pending',
      payment_status: booking.paymentStatus || 'Unpaid'
    };
  }

  window.LiveInnSupabaseBookings = {
    projectId: SUPABASE_PROJECT_ID,
    url: SUPABASE_URL,
    isConfigured: function () {
      return Boolean(SUPABASE_URL && SUPABASE_PUBLISHABLE_KEY);
    },
    saveBooking: function (booking) {
      var endpoint = SUPABASE_URL + '/rest/v1/bookings';
      var payload = toBookingRow(booking);
      return fetch(endpoint, {
        method: 'POST',
        headers: baseHeaders({ 'Prefer': 'return=minimal' }),
        body: JSON.stringify(payload)
      }).then(function (res) {
        if (!res.ok) {
          return parseErrorResponse(res, 'Unable to save booking to Supabase.').then(function (err) {
            throw err;
          });
        }
        return payload;
      });
    },
    saveEnquiry: function (enquiry) {
      var endpoint = SUPABASE_URL + '/rest/v1/enquiries';
      var payload = {
        name: enquiry.name,
        phone: enquiry.phone || '',
        message: enquiry.message
      };
      return fetch(endpoint, {
        method: 'POST',
        headers: baseHeaders({ 'Prefer': 'return=minimal' }),
        body: JSON.stringify(payload)
      }).then(function (res) {
        if (!res.ok) {
          return parseErrorResponse(res, 'Unable to save enquiry to Supabase.').then(function (err) {
            throw err;
          });
        }
        return payload;
      });
    },
    fetchBookings: function () {
      var endpoint = SUPABASE_URL + '/rest/v1/bookings?select=*&order=created_at.desc';
      return fetch(endpoint, {
        method: 'GET',
        headers: baseHeaders()
      }).then(function (res) {
        if (!res.ok) {
          return parseErrorResponse(res, 'Unable to load bookings from Supabase.').then(function (err) {
            throw err;
          });
        }
        return res.json();
      });
    },
    fetchEnquiries: function () {
      var endpoint = SUPABASE_URL + '/rest/v1/enquiries?select=*&order=created_at.desc';
      return fetch(endpoint, {
        method: 'GET',
        headers: baseHeaders()
      }).then(function (res) {
        if (!res.ok) {
          return parseErrorResponse(res, 'Unable to load enquiries from Supabase.').then(function (err) {
            throw err;
          });
        }
        return res.json();
      });
    },
    updateBookingStatus: function (bookingCode, bookingStatus, paymentStatus) {
      if (!bookingCode) {
        return Promise.reject(new Error('Missing booking code.'));
      }
      var allowedStatuses = ['Pending', 'Confirmed', 'Cancelled', 'Completed'];
      var mappedStatus = allowedStatuses.indexOf(bookingStatus) >= 0
        ? bookingStatus
        : (bookingStatus === 'Rejected' ? 'Cancelled' : 'Pending');
      var mappedPayment = (paymentStatus === 'Verified') ? 'Verified' : 'Unpaid';
      var endpoint = SUPABASE_URL + '/rest/v1/bookings?booking_code=eq.' + encodeURIComponent(bookingCode);
      var payload = {
        booking_status: mappedStatus,
        payment_status: mappedPayment
      };
      return fetch(endpoint, {
        method: 'PATCH',
        headers: baseHeaders({ 'Prefer': 'return=minimal' }),
        body: JSON.stringify(payload)
      }).then(function (res) {
        if (!res.ok) {
          return parseErrorResponse(res, 'Unable to update booking status in Supabase.').then(function (err) {
            throw err;
          });
        }
        return payload;
      });
    }
  };
})();
