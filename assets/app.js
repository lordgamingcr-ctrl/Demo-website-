(function () {
  'use strict';

  var SETTINGS = {
    propertyName: 'Live Inn Stay B&B',
    tagline: 'A quiet, welcoming homestay retreat in Dehradun, Uttarakhand.',
    address: 'Lane No. 1, Malviya Nagar, Industrial Area, Dehradun, Uttarakhand – 248001',
    landmark: 'Indresh Hospital, Dehrakhas',
    phone: '+91 8420 23 20 24',
    whatsapp: '918420232024',
    email: 'lordgamingcr@gmail.com',
    mapsUrl: 'https://www.google.com/maps/search/?api=1&query=Indresh+Hospital+Dehrakhas+Dehradun+Uttarakhand+248001',
    checkInTime: '12:00 PM',
    checkOutTime: '11:00 AM'
  };

  var THANK_YOU_MESSAGE = 'For booking a room, please call or WhatsApp us. Thank you. Have a wonderful day ahead.';

  var KEYS = {
    bookings: 'liveinn_web_bookings_v1',
    enquiries: 'liveinn_web_enquiries_v1',
    blocked: 'liveinn_web_blocked_v1'
  };

  var ROOMS = [
    {
      id: 'demo_deluxe_garden',
      name: 'Deluxe Garden Room',
      type: 'Deluxe',
      description: 'Sunlit cream-and-sage room with balcony seating overlooking greenery. Calm, restful space for couples or business visitors.',
      bed: '1 Queen Bed',
      price: 2800,
      capacity: 2,
      amenities: ['Wi-Fi', 'Air Conditioning', 'Morning Tea', 'Private Balcony'],
      image: './assets/images/img_room_deluxe.jpg'
    },
    {
      id: 'demo_family_suite',
      name: 'Family Terrace Suite',
      type: 'Suite',
      description: 'Spacious homestay suite tailored for families visiting Dehradun or Indresh Hospital, with lounge corner and natural daylight.',
      bed: '1 King Bed + 1 Daybed',
      price: 4200,
      capacity: 4,
      amenities: ['Family Seating', 'Wi-Fi', 'Geyser', 'Work Desk'],
      image: './assets/images/img_room_suite.jpg'
    },
    {
      id: 'demo_cozy_standard',
      name: 'Comfort Homestay Room',
      type: 'Standard',
      description: 'Restful room with crisp linens and warm hospitality — ideal for solo travelers or quiet overnight stays.',
      bed: '1 Double Bed',
      price: 2200,
      capacity: 2,
      amenities: ['Fresh Linens', 'Attached Bath', 'Parking Enquiry'],
      image: './assets/images/img_dining_garden.jpg'
    }
  ];

  var GALLERY = [
    { id: 'g1', title: 'Villa Exterior', category: 'Property', caption: 'Warm, quiet homestay exterior in Malviya Nagar, Dehradun.', image: './assets/images/img_hero_property.jpg' },
    { id: 'g2', title: 'Deluxe Garden Room', category: 'Rooms', caption: 'Sunlit cream-and-sage interiors with calm natural tones.', image: './assets/images/img_room_deluxe.jpg' },
    { id: 'g3', title: 'Family Terrace Suite', category: 'Rooms', caption: 'Generous seating and comfortable sleeping layout for families.', image: './assets/images/img_room_suite.jpg' },
    { id: 'g4', title: 'Morning Veranda & Chai', category: 'Food', caption: 'Relaxed breakfast and tea corner surrounded by greenery.', image: './assets/images/img_dining_garden.jpg' }
  ];

  var REVIEWS = [
    { name: 'Guest Review', rating: 5, text: 'Peaceful atmosphere near Indresh Hospital, ideal for quiet stays in Dehradun.' },
    { name: 'Family Stay', rating: 5, text: 'Warm, clean homestay feel with easy communication via phone and WhatsApp.' }
  ];

  var VALID_ROUTES = ['home', 'rooms', 'gallery', 'contact', 'profile', 'admin'];

  var ui = {
    route: 'home',
    roomType: 'All',
    roomSearch: '',
    checkIn: addDaysIso(todayIso(), 1),
    checkOut: addDaysIso(todayIso(), 2),
    galleryCat: 'All',
    adminTab: 'overview',
    bookingOverlay: null,
    remoteBookings: [],
    remoteEnquiries: [],
    remoteSyncing: false,
    remoteSyncError: null,
    remoteLastSyncedAt: null
  };

  function esc(val) {
    return String(val == null ? '' : val)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function formatInr(n) {
    return '₹' + (Number(n) || 0).toLocaleString('en-IN');
  }

  function todayIso() {
    var d = new Date();
    return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
  }

  function addDaysIso(iso, days) {
    var d = new Date(iso + 'T00:00:00');
    d.setDate(d.getDate() + days);
    return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
  }

  function nightsBetween(ci, co) {
    var a = new Date(ci + 'T00:00:00').getTime();
    var b = new Date(co + 'T00:00:00').getTime();
    if (isNaN(a) || isNaN(b)) return 0;
    return Math.round((b - a) / 86400000);
  }

  function enumerateStayDates(ci, co) {
    var n = nightsBetween(ci, co);
    var out = [];
    for (var i = 0; i < n; i++) out.push(addDaysIso(ci, i));
    return out;
  }

  function formatDisplayDate(iso) {
    var d = new Date(iso + 'T00:00:00');
    if (isNaN(d.getTime())) return iso;
    return d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
  }

  function toast(msg) {
    var root = document.getElementById('toast-root');
    if (!root) return;
    var el = document.createElement('div');
    el.className = 'toast';
    el.textContent = msg;
    root.appendChild(el);
    setTimeout(function () { if (el.parentNode) el.parentNode.removeChild(el); }, 3400);
  }

  // ---- LocalStorage helpers ----
  function readJson(key, fallback) {
    try {
      var raw = localStorage.getItem(key);
      if (!raw) return fallback;
      return JSON.parse(raw);
    } catch (_) {
      return fallback;
    }
  }

  function writeJson(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch (_) {
      toast('Storage is full or unavailable in this browser.');
    }
  }

  function getBookings() { return readJson(KEYS.bookings, []); }
  function saveBookings(list) { writeJson(KEYS.bookings, list); }
  function getEnquiries() { return readJson(KEYS.enquiries, []); }
  function saveEnquiries(list) { writeJson(KEYS.enquiries, list); }
  function getBlockedDates() { return readJson(KEYS.blocked, []); }
  function saveBlockedDates(list) { writeJson(KEYS.blocked, list); }

  function mapSupabaseBookingRow(row) {
    var createdMs = row.created_at ? Date.parse(row.created_at) : 0;
    return {
      id: row.id ? String(row.id) : ('sb_' + (row.booking_code || Date.now())),
      bookingCode: row.booking_code || '',
      userId: row.user_id || null,
      roomId: row.room_id || '',
      roomName: row.room_name || '',
      guestName: row.guest_name || '',
      guestEmail: row.guest_email || '',
      guestPhone: row.guest_phone || '',
      checkIn: row.check_in || '',
      checkOut: row.check_out || '',
      nights: Number(row.nights) || 1,
      adults: Number(row.adults) || 1,
      children: Number(row.children) || 0,
      pricePerNight: Number(row.price_per_night) || 0,
      totalAmount: Number(row.total_amount) || 0,
      specialRequests: row.special_requests || '',
      bookingStatus: row.booking_status || 'Pending',
      paymentStatus: row.payment_status || 'Unpaid',
      createdAt: isNaN(createdMs) ? 0 : createdMs,
      fromSupabase: true
    };
  }

  function mapSupabaseEnquiryRow(row) {
    var createdMs = row.created_at ? Date.parse(row.created_at) : 0;
    return {
      id: row.id ? String(row.id) : ('sb_enq_' + Date.now()),
      name: row.name || '',
      phone: row.phone || '',
      message: row.message || '',
      createdAt: isNaN(createdMs) ? 0 : createdMs,
      fromSupabase: true
    };
  }

  function getMergedAdminBookings() {
    var byCode = {};
    var out = [];
    ui.remoteBookings.forEach(function (rb) {
      var key = rb.bookingCode || rb.id;
      if (!byCode[key]) {
        byCode[key] = true;
        out.push(rb);
      }
    });
    getBookings().forEach(function (lb) {
      var key = lb.bookingCode || lb.id;
      if (!byCode[key]) {
        byCode[key] = true;
        out.push(lb);
      }
    });
    return out.sort(function (a, b) { return (b.createdAt || 0) - (a.createdAt || 0); });
  }

  function getMergedAdminEnquiries() {
    var seen = {};
    var out = [];
    ui.remoteEnquiries.forEach(function (re) {
      var sig = (re.name + '|' + (re.phone || '') + '|' + re.message).trim().toLowerCase();
      seen[re.id] = true;
      seen[sig] = true;
      out.push(re);
    });
    getEnquiries().forEach(function (le) {
      var sig = (le.name + '|' + (le.phone || '') + '|' + le.message).trim().toLowerCase();
      if (!seen[le.id] && !seen[sig]) {
        seen[le.id] = true;
        seen[sig] = true;
        out.push(le);
      }
    });
    return out.sort(function (a, b) { return (b.createdAt || 0) - (a.createdAt || 0); });
  }

  function syncAdminSupabaseData(silent) {
    var bridge = window.LiveInnSupabaseBookings || null;
    if (!bridge || !bridge.isConfigured() || typeof bridge.fetchBookings !== 'function') {
      ui.remoteSyncError = 'Supabase connection is not loaded.';
      if (ui.route === 'admin') render();
      return;
    }
    if (ui.remoteSyncing) return;
    ui.remoteSyncing = true;
    ui.remoteSyncError = null;
    if (ui.route === 'admin') render();

    var bookingsPromise = bridge.fetchBookings();
    var enquiriesPromise = typeof bridge.fetchEnquiries === 'function'
      ? bridge.fetchEnquiries()
      : Promise.resolve([]);

    Promise.all([bookingsPromise, enquiriesPromise]).then(function (results) {
      var bkRows = Array.isArray(results[0]) ? results[0] : [];
      var enqRows = Array.isArray(results[1]) ? results[1] : [];
      ui.remoteBookings = bkRows.map(mapSupabaseBookingRow);
      ui.remoteEnquiries = enqRows.map(mapSupabaseEnquiryRow);
      ui.remoteSyncError = null;
      ui.remoteLastSyncedAt = new Date();
      ui.remoteSyncing = false;
      if (!silent) {
        toast('Synced ' + ui.remoteBookings.length + ' bookings & ' + ui.remoteEnquiries.length + ' enquiries from Supabase.');
      }
      if (ui.route === 'admin') render();
    }).catch(function (err) {
      ui.remoteSyncError = (err && err.message) ? err.message : 'Unable to load data from Supabase.';
      ui.remoteSyncing = false;
      if (!silent) toast(ui.remoteSyncError);
      if (ui.route === 'admin') render();
    });
  }

  function generateBookingCode() {
    var chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
    var out = 'LI-';
    var arr = new Uint8Array(6);
    if (window.crypto && window.crypto.getRandomValues) {
      window.crypto.getRandomValues(arr);
      for (var i = 0; i < 6; i++) out += chars[arr[i] % chars.length];
    } else {
      for (var j = 0; j < 6; j++) out += chars[Math.floor(Math.random() * chars.length)];
    }
    return out;
  }

  function isRoomAvailable(roomId, checkIn, checkOut) {
    var dates = enumerateStayDates(checkIn, checkOut);
    if (!dates.length) return true;
    var blocked = getBlockedDates();
    var hasBlocked = blocked.some(function (b) {
      return b.roomId === roomId && dates.indexOf(b.date) >= 0;
    });
    if (hasBlocked) return false;
    var bookings = getBookings();
    var hasConfirmed = bookings.some(function (bk) {
      if (bk.roomId !== roomId || bk.bookingStatus !== 'Confirmed') return false;
      var bkDates = enumerateStayDates(bk.checkIn, bk.checkOut);
      return dates.some(function (d) { return bkDates.indexOf(d) >= 0; });
    });
    return !hasConfirmed;
  }

  function getActiveNights() {
    var n = nightsBetween(ui.checkIn, ui.checkOut);
    return n > 0 ? n : 1;
  }

  function statusPillClass(status) {
    if (status === 'Confirmed' || status === 'Verified' || status === 'Available') return 'pill-ok';
    if (status === 'Pending' || status === 'New') return 'pill-warn';
    if (status === 'Cancelled' || status === 'Blocked' || status === 'Unpaid') return 'pill-danger';
    return 'pill-info';
  }

  function buildWhatsAppBookingMessage(bk) {
    return [
      'Hello Live Inn Stay B&B! I have submitted a booking request.',
      '',
      'Reference: ' + bk.bookingCode,
      'Guest: ' + bk.guestName,
      bk.guestPhone ? 'Phone: ' + bk.guestPhone : '',
      'Room: ' + bk.roomName,
      'Check-In: ' + formatDisplayDate(bk.checkIn),
      'Check-Out: ' + formatDisplayDate(bk.checkOut) + ' (' + bk.nights + ' night(s))',
      'Guests: ' + bk.adults + ' Adult(s), ' + bk.children + ' Child(ren)',
      'Total Price: ' + formatInr(bk.totalAmount),
      bk.specialRequests ? 'Note: ' + bk.specialRequests : ''
    ].filter(Boolean).join('\n');
  }

  function navigate(route) {
    ui.route = VALID_ROUTES.indexOf(route) >= 0 ? route : 'home';
    if (window.location.hash !== '#' + ui.route) {
      window.location.hash = '#' + ui.route;
    }
    var nav = document.getElementById('site-nav');
    if (nav) nav.classList.remove('open');
    var toggle = document.getElementById('menu-toggle');
    if (toggle) toggle.setAttribute('aria-expanded', 'false');
    render();
    if (ui.route === 'admin') {
      syncAdminSupabaseData(true);
    }
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function renderNavState() {
    document.querySelectorAll('[data-nav]').forEach(function (el) {
      if (el.closest('.site-nav') && !el.classList.contains('btn')) {
        el.classList.toggle('active', el.getAttribute('data-nav') === ui.route);
      }
    });
  }

  function renderRoomCard(r) {
    var nights = getActiveNights();
    var total = nights * r.price;
    var avail = isRoomAvailable(r.id, ui.checkIn, ui.checkOut);
    return '<article class="card room-card">' +
      '<img src="' + esc(r.image) + '" alt="' + esc(r.name) + '" loading="lazy" />' +
      '<div class="card-body">' +
        '<div class="meta-row">' +
          '<div class="row" style="gap:6px;">' +
            '<span class="chip">' + esc(r.type) + '</span>' +
            '<span class="pill ' + (avail ? 'pill-ok' : 'pill-danger') + '">' + (avail ? 'Available' : 'Blocked') + '</span>' +
          '</div>' +
          '<span class="muted small">' + esc(r.bed) + ' · up to ' + r.capacity + ' guests</span>' +
        '</div>' +
        '<h3>' + esc(r.name) + '</h3>' +
        '<p class="muted">' + esc(r.description) + '</p>' +
        '<div class="amenities">' + r.amenities.map(function (a) { return '<span class="chip">' + esc(a) + '</span>'; }).join('') + '</div>' +
        '<div class="total-strip">' +
          '<span>Total (' + nights + ' night' + (nights === 1 ? '' : 's') + ')</span>' +
          '<strong>' + formatInr(total) + '</strong>' +
        '</div>' +
        '<div class="meta-row">' +
          '<span class="room-price">' + formatInr(r.price) + ' <small>/ night</small></span>' +
          '<button type="button" class="btn btn-primary btn-sm" data-book-room="' + esc(r.id) + '"' + (avail ? '' : ' disabled') + '>' + (avail ? 'Book Now' : 'Unavailable') + '</button>' +
        '</div>' +
      '</div>' +
    '</article>';
  }

  function renderHome() {
    return '<section class="hero">' +
      '<img class="hero-bg" src="./assets/images/img_hero_property.jpg" alt="Live Inn Stay B&amp;B Dehradun" />' +
      '<div class="container hero-content">' +
        '<span class="eyebrow">Dehradun · Near Indresh Hospital</span>' +
        '<h1>Quiet, welcoming homestay comfort at Live Inn Stay B&amp;B.</h1>' +
        '<p>Reserve your stay in Lane No. 1, Malviya Nagar, Industrial Area, Dehrakhas, check live total prices, and connect with us directly.</p>' +
        '<div class="hero-actions">' +
          '<a href="#rooms" class="btn btn-brass" data-nav="rooms">Book Your Stay</a>' +
          '<a href="#profile" class="btn btn-outline-light" data-nav="profile">My Bookings</a>' +
          '<a href="https://wa.me/' + SETTINGS.whatsapp + '" target="_blank" rel="noopener noreferrer" class="btn btn-outline-light">WhatsApp Us</a>' +
        '</div>' +
      '</div>' +
    '</section>' +
    '<section class="section"><div class="container">' +
      '<form class="search-bar" id="home-search-form">' +
        '<div class="field"><label for="hs-in">Check-In</label><input id="hs-in" type="date" value="' + esc(ui.checkIn) + '" /></div>' +
        '<div class="field"><label for="hs-out">Check-Out</label><input id="hs-out" type="date" value="' + esc(ui.checkOut) + '" /></div>' +
        '<div class="field"><label for="hs-type">Room Type</label><select id="hs-type">' +
          ['All', 'Deluxe', 'Suite', 'Standard'].map(function (t) { return '<option value="' + t + '"' + (ui.roomType === t ? ' selected' : '') + '>' + t + '</option>'; }).join('') +
        '</select></div>' +
        '<button type="submit" class="btn btn-primary">Check Availability</button>' +
      '</form>' +
    '</div></section>' +
    '<section class="section"><div class="container">' +
      '<div class="section-header"><div><span class="eyebrow">Featured Stays</span><h2>Rooms &amp; Booking</h2></div>' +
      '<a href="#rooms" class="btn btn-outline btn-sm" data-nav="rooms">View All Rooms</a></div>' +
      '<div class="notice-banner">' + esc(THANK_YOU_MESSAGE) + ' Direct Phone / WhatsApp: <strong>' + esc(SETTINGS.phone) + '</strong></div>' +
      '<div class="grid-3">' + ROOMS.map(renderRoomCard).join('') + '</div>' +
    '</div></section>' +
    '<section class="section"><div class="container">' +
      '<div class="section-header"><div><span class="eyebrow">Hospitality</span><h2>Guest Impressions</h2></div></div>' +
      '<div class="grid-2">' + REVIEWS.map(function (rev) {
        return '<div class="card"><div class="card-body">' +
          '<div class="stars" aria-label="' + rev.rating + ' out of 5 stars">' + '★'.repeat(rev.rating) + '</div>' +
          '<p>“' + esc(rev.text) + '”</p>' +
          '<span class="muted small">— ' + esc(rev.name) + '</span>' +
        '</div></div>';
      }).join('') + '</div>' +
    '</div></section>';
  }

  function renderRooms() {
    var nights = getActiveNights();
    var filtered = ROOMS.filter(function (r) {
      var matchType = ui.roomType === 'All' || r.type === ui.roomType;
      var q = ui.roomSearch.trim().toLowerCase();
      var matchQ = !q || r.name.toLowerCase().indexOf(q) >= 0 || r.description.toLowerCase().indexOf(q) >= 0 || r.amenities.some(function (a) { return a.toLowerCase().indexOf(q) >= 0; });
      return matchType && matchQ;
    });
    return '<section class="section"><div class="container stack">' +
      '<div><span class="eyebrow">Accommodations</span><h2>Rooms &amp; Online Booking</h2>' +
      '<p class="muted" style="margin-top:6px;">Select dates to check availability and live total prices. After booking, tap WhatsApp or Call to notify our desk immediately.</p></div>' +
      '<div class="local-note">Submitted booking requests are saved directly to your <strong>Supabase</strong> database table (<code>bookings</code>).</div>' +
      '<div class="search-bar">' +
        '<div class="field"><label for="rs-q">Search</label><input id="rs-q" type="text" placeholder="Balcony, suite, Wi-Fi..." value="' + esc(ui.roomSearch) + '" /></div>' +
        '<div class="field"><label for="rs-in">Check-In</label><input id="rs-in" type="date" value="' + esc(ui.checkIn) + '" /></div>' +
        '<div class="field"><label for="rs-out">Check-Out</label><input id="rs-out" type="date" value="' + esc(ui.checkOut) + '" /></div>' +
      '</div>' +
      '<div class="meta-row">' +
        '<div class="row">' + ['All', 'Deluxe', 'Suite', 'Standard'].map(function (t) {
          return '<button type="button" class="chip ' + (ui.roomType === t ? 'active' : '') + '" data-room-type="' + t + '">' + t + '</button>';
        }).join('') + '</div>' +
        '<span class="pill pill-info">Total prices for ' + nights + ' night' + (nights === 1 ? '' : 's') + '</span>' +
      '</div>' +
      (filtered.length
        ? '<div class="grid-3">' + filtered.map(renderRoomCard).join('') + '</div>'
        : '<div class="empty-state"><h3>No matching rooms</h3><p>Try clearing your search or switching room category.</p></div>') +
    '</div></section>';
  }

  function renderGallery() {
    var filtered = GALLERY.filter(function (g) { return ui.galleryCat === 'All' || g.category === ui.galleryCat; });
    return '<section class="section"><div class="container stack">' +
      '<div><span class="eyebrow">Visual Tour</span><h2>Property Gallery</h2></div>' +
      '<div class="row">' + ['All', 'Property', 'Rooms', 'Food'].map(function (c) {
        return '<button type="button" class="chip ' + (ui.galleryCat === c ? 'active' : '') + '" data-gal-cat="' + c + '">' + c + '</button>';
      }).join('') + '</div>' +
      '<div class="grid-2">' + filtered.map(function (g) {
        return '<button type="button" class="card gallery-card" data-lightbox="' + esc(g.id) + '">' +
          '<img src="' + esc(g.image) + '" alt="' + esc(g.title) + '" loading="lazy" />' +
          '<div class="card-body"><span class="chip">' + esc(g.category) + '</span><h3>' + esc(g.title) + '</h3><p class="muted">' + esc(g.caption) + '</p></div>' +
        '</button>';
      }).join('') + '</div>' +
    '</div></section>';
  }

  function renderContact() {
    return '<section class="section"><div class="container stack">' +
      '<div><span class="eyebrow">Reach Us</span><h2>Contact &amp; Directions</h2>' +
      '<p class="muted" style="margin-top:6px;">' + esc(THANK_YOU_MESSAGE) + '</p></div>' +
      '<div class="grid-2">' +
        '<div class="card"><div class="card-body stack">' +
          '<h3>' + esc(SETTINGS.propertyName) + '</h3>' +
          '<p>' + esc(SETTINGS.address) + '</p>' +
          '<p class="muted">Landmark: ' + esc(SETTINGS.landmark) + '</p>' +
          '<p><strong>Phone / WhatsApp:</strong> <a href="tel:+918420232024">' + esc(SETTINGS.phone) + '</a></p>' +
          '<p><strong>Email:</strong> <a href="mailto:' + esc(SETTINGS.email) + '">' + esc(SETTINGS.email) + '</a></p>' +
          '<p class="muted small">Check-in: ' + esc(SETTINGS.checkInTime) + ' · Check-out: ' + esc(SETTINGS.checkOutTime) + '</p>' +
          '<div class="row">' +
            '<a href="tel:+918420232024" class="btn btn-primary btn-sm">Call Hotel</a>' +
            '<a href="https://wa.me/' + SETTINGS.whatsapp + '" target="_blank" rel="noopener noreferrer" class="btn btn-outline btn-sm">WhatsApp</a>' +
            '<a href="' + esc(SETTINGS.mapsUrl) + '" target="_blank" rel="noopener noreferrer" class="btn btn-outline btn-sm">Google Maps</a>' +
          '</div>' +
        '</div></div>' +
        '<div class="card"><form class="card-body stack" id="enquiry-form" novalidate>' +
          '<h3>Send Enquiry / WhatsApp</h3>' +
          '<p class="muted">Save your enquiry here or send it directly to us on WhatsApp.</p>' +
          '<div class="field"><label for="enq-name">Your Name</label><input id="enq-name" value="" placeholder="e.g. Amit Sharma" required /></div>' +
          '<div class="field"><label for="enq-phone">Phone Number</label><input id="enq-phone" value="" placeholder="+91 ..." /></div>' +
          '<div class="field"><label for="enq-msg">Message / Preferred Dates</label><textarea id="enq-msg" placeholder="Room preference, check-in date, guests..." required></textarea></div>' +
          '<div class="row">' +
            '<button type="submit" class="btn btn-primary">Save Enquiry</button>' +
            '<button type="button" class="btn btn-outline" id="enq-wa-btn">Send via WhatsApp</button>' +
          '</div>' +
        '</form></div>' +
      '</div>' +
    '</div></section>';
  }

  function renderProfile() {
    var myBookings = getBookings()
      .sort(function (a, b) { return (b.createdAt || 0) - (a.createdAt || 0); });

    return '<section class="section"><div class="container stack">' +
      '<div class="card"><div class="card-body">' +
        '<div class="meta-row">' +
          '<div>' +
            '<span class="eyebrow">Guest Reservations</span>' +
            '<h2>My Bookings</h2>' +
            '<p class="muted">View recent booking requests made in this browser and print receipts.</p>' +
          '</div>' +
          '<div class="row">' +
            '<a href="#admin" class="btn btn-dark btn-sm" data-nav="admin">Admin Panel</a>' +
            '<a href="#rooms" class="btn btn-primary btn-sm" data-nav="rooms">New Booking</a>' +
          '</div>' +
        '</div>' +
      '</div></div>' +
      '<div class="local-note">New booking requests are saved to your <strong>Supabase</strong> database. Recent bookings made in this browser also appear below for quick receipt printing.</div>' +
      '<h3>My Bookings (' + myBookings.length + ')</h3>' +
      (myBookings.length
        ? '<div class="stack">' + myBookings.map(function (b) {
            var waText = encodeURIComponent(buildWhatsAppBookingMessage(b));
            return '<article class="card"><div class="card-body stack">' +
              '<div class="meta-row">' +
                '<strong>' + esc(b.bookingCode) + '</strong>' +
                '<div class="row" style="gap:6px;">' +
                  '<span class="pill ' + statusPillClass(b.bookingStatus) + '">' + esc(b.bookingStatus) + '</span>' +
                  '<span class="pill ' + statusPillClass(b.paymentStatus) + '">' + esc(b.paymentStatus) + '</span>' +
                '</div>' +
              '</div>' +
              '<div class="meta-row">' +
                '<div>' +
                  '<h4>' + esc(b.roomName) + '</h4>' +
                  '<p class="muted">' + esc(formatDisplayDate(b.checkIn)) + ' → ' + esc(formatDisplayDate(b.checkOut)) + ' · ' + b.nights + ' night(s) · ' + b.adults + ' adult(s), ' + b.children + ' child(ren)</p>' +
                '</div>' +
                '<span class="room-price">' + formatInr(b.totalAmount) + '</span>' +
              '</div>' +
              (b.specialRequests ? '<p class="muted small">Note: ' + esc(b.specialRequests) + '</p>' : '') +
              '<div class="row no-print">' +
                '<a href="https://wa.me/' + SETTINGS.whatsapp + '?text=' + waText + '" target="_blank" rel="noopener noreferrer" class="btn btn-primary btn-sm">WhatsApp Host</a>' +
                '<button type="button" class="btn btn-outline btn-sm" data-print-booking="' + esc(b.id) + '">Print Receipt</button>' +
                (b.bookingStatus === 'Pending' || b.bookingStatus === 'Confirmed'
                  ? '<button type="button" class="btn btn-danger btn-sm" data-cancel-booking="' + esc(b.id) + '">Cancel</button>'
                  : '') +
              '</div>' +
            '</div></article>';
          }).join('') + '</div>'
        : '<div class="empty-state"><h3>No bookings yet</h3><p>Explore our rooms and submit your first booking request.</p><div style="margin-top:14px;"><a href="#rooms" class="btn btn-primary btn-sm" data-nav="rooms">Browse Rooms</a></div></div>') +
    '</div></section>';
  }

  function renderAdmin() {
    var bookings = getMergedAdminBookings();
    var enquiries = getMergedAdminEnquiries();
    var blocked = getBlockedDates();
    var pending = bookings.filter(function (b) { return b.bookingStatus === 'Pending'; }).length;
    var confirmed = bookings.filter(function (b) { return b.bookingStatus === 'Confirmed'; }).length;
    var revenue = bookings.filter(function (b) { return b.paymentStatus === 'Verified' && b.bookingStatus !== 'Cancelled'; })
      .reduce(function (sum, b) { return sum + (Number(b.totalAmount) || 0); }, 0);

    var syncStatusText = ui.remoteSyncing
      ? 'Syncing live bookings and enquiries from Supabase...'
      : (ui.remoteSyncError
        ? ('Supabase error: ' + ui.remoteSyncError)
        : (ui.remoteLastSyncedAt
          ? ('Live from Supabase (' + ui.remoteBookings.length + ' bookings, ' + ui.remoteEnquiries.length + ' enquiries) · Updated ' + ui.remoteLastSyncedAt.toLocaleTimeString('en-IN'))
          : 'Ready to load live data from Supabase.'));

    var syncPillClass = ui.remoteSyncError ? 'pill-danger' : (ui.remoteSyncing ? 'pill-warn' : 'pill-ok');
    var syncPillLabel = ui.remoteSyncError ? 'Sync Error' : (ui.remoteSyncing ? 'Syncing...' : 'Live Sync');

    var tabs = '<div class="admin-tabs">' +
      ['overview', 'bookings', 'availability', 'enquiries'].map(function (t) {
        var countLabel = t === 'bookings' ? ' (' + bookings.length + ')' : (t === 'enquiries' ? ' (' + enquiries.length + ')' : '');
        return '<button type="button" class="' + (ui.adminTab === t ? 'active' : '') + '" data-admin-tab="' + t + '">' +
          t.charAt(0).toUpperCase() + t.slice(1) + countLabel +
        '</button>';
      }).join('') +
    '</div>';

    var body = '';
    if (ui.adminTab === 'overview') {
      body = '<div class="grid-4">' +
        '<div class="kpi-card"><div class="kpi-label">Total Bookings</div><div class="kpi-value">' + bookings.length + '</div></div>' +
        '<div class="kpi-card"><div class="kpi-label">Pending Approval</div><div class="kpi-value">' + pending + '</div></div>' +
        '<div class="kpi-card"><div class="kpi-label">Confirmed Stays</div><div class="kpi-value">' + confirmed + '</div></div>' +
        '<div class="kpi-card"><div class="kpi-label">Verified Revenue</div><div class="kpi-value">' + formatInr(revenue) + '</div></div>' +
      '</div>' +
      '<div class="card"><div class="card-body stack">' +
        '<div class="meta-row"><h3>Supabase Live Data</h3><span class="pill ' + syncPillClass + '">' + esc(syncPillLabel) + '</span></div>' +
        '<div class="local-note">' + esc(syncStatusText) + '</div>' +
        '<div class="row">' +
          '<button type="button" class="btn btn-primary btn-sm" id="sync-supabase-btn"' + (ui.remoteSyncing ? ' disabled' : '') + '>' + (ui.remoteSyncing ? 'Refreshing...' : 'Refresh from Supabase') + '</button>' +
          '<button type="button" class="btn btn-outline btn-sm" id="export-csv-btn">Download Bookings CSV</button>' +
          '<button type="button" class="btn btn-outline btn-sm" data-admin-tab="bookings">Manage Bookings</button>' +
        '</div>' +
      '</div></div>';
    } else if (ui.adminTab === 'bookings') {
      body = bookings.length
        ? '<div class="stack">' + bookings.map(function (b) {
            return '<article class="card"><div class="card-body stack">' +
              '<div class="meta-row">' +
                '<div><strong>' + esc(b.bookingCode) + '</strong> · ' + esc(b.guestName) + ' (' + esc(b.guestPhone || b.guestEmail) + ')' +
                (b.fromSupabase ? ' <span class="chip">Supabase</span>' : '') + '</div>' +
                '<div class="row" style="gap:6px;">' +
                  '<span class="pill ' + statusPillClass(b.bookingStatus) + '">' + esc(b.bookingStatus) + '</span>' +
                  '<span class="pill ' + statusPillClass(b.paymentStatus) + '">' + esc(b.paymentStatus) + '</span>' +
                '</div>' +
              '</div>' +
              '<p class="muted">' + esc(b.roomName) + ' · ' + esc(formatDisplayDate(b.checkIn)) + ' → ' + esc(formatDisplayDate(b.checkOut)) + ' · ' + formatInr(b.totalAmount) + '</p>' +
              (b.specialRequests ? '<p class="muted small">Note: ' + esc(b.specialRequests) + '</p>' : '') +
              '<div class="row">' +
                '<button type="button" class="btn btn-primary btn-sm" data-adm-bk="' + esc(b.bookingCode || b.id) + '" data-adm-id="' + esc(b.id) + '" data-status="Confirmed" data-pay="' + esc(b.paymentStatus) + '">Confirm</button>' +
                '<button type="button" class="btn btn-brass btn-sm" data-adm-bk="' + esc(b.bookingCode || b.id) + '" data-adm-id="' + esc(b.id) + '" data-status="Confirmed" data-pay="Verified">Verify Pay</button>' +
                '<button type="button" class="btn btn-outline btn-sm" data-adm-bk="' + esc(b.bookingCode || b.id) + '" data-adm-id="' + esc(b.id) + '" data-status="Completed" data-pay="' + esc(b.paymentStatus) + '">Complete</button>' +
                '<button type="button" class="btn btn-danger btn-sm" data-adm-bk="' + esc(b.bookingCode || b.id) + '" data-adm-id="' + esc(b.id) + '" data-status="Cancelled" data-pay="' + esc(b.paymentStatus) + '">Cancel</button>' +
              '</div>' +
            '</div></article>';
          }).join('') + '</div>'
        : '<div class="empty-state"><h3>No bookings yet</h3><p>Live bookings from Supabase and this browser will appear here.</p></div>';
    } else if (ui.adminTab === 'availability') {
      body = '<div class="card"><form class="card-body stack" id="block-date-form">' +
        '<h3>Block a Date</h3>' +
        '<div class="grid-3">' +
          '<div class="field"><label for="bd-room">Room</label><select id="bd-room">' +
            ROOMS.map(function (r) { return '<option value="' + esc(r.id) + '">' + esc(r.name) + '</option>'; }).join('') +
          '</select></div>' +
          '<div class="field"><label for="bd-date">Date</label><input id="bd-date" type="date" value="' + esc(todayIso()) + '" required /></div>' +
          '<div style="display:flex;align-items:end;"><button type="submit" class="btn btn-primary">Block Date</button></div>' +
        '</div>' +
      '</form></div>' +
      (blocked.length
        ? '<div class="stack">' + blocked.map(function (item) {
            var room = ROOMS.find(function (r) { return r.id === item.roomId; });
            return '<div class="export-row"><span><strong>' + esc(room ? room.name : item.roomId) + '</strong> · ' + esc(formatDisplayDate(item.date)) + '</span>' +
              '<button type="button" class="btn btn-outline btn-sm" data-unblock-key="' + esc(item.roomId + '|' + item.date) + '">Unblock</button></div>';
          }).join('') + '</div>'
        : '<div class="empty-state"><p>No manually blocked dates.</p></div>');
    } else {
      body = enquiries.length
        ? '<div class="stack">' + enquiries.map(function (enq) {
            return '<article class="card"><div class="card-body stack">' +
              '<div class="meta-row"><strong>' + esc(enq.name) + (enq.fromSupabase ? ' <span class="chip">Supabase</span>' : '') + '</strong><span class="muted small">' + esc(enq.phone || '') + '</span></div>' +
              '<p>' + esc(enq.message) + '</p>' +
              '<div class="row">' +
                '<a href="https://wa.me/' + SETTINGS.whatsapp + '?text=' + encodeURIComponent('Hi ' + enq.name + ', regarding your enquiry: ' + enq.message) + '" target="_blank" rel="noopener noreferrer" class="btn btn-outline btn-sm">Reply on WhatsApp</a>' +
                (enq.fromSupabase ? '' : '<button type="button" class="btn btn-danger btn-sm" data-del-enq="' + esc(enq.id) + '">Remove</button>') +
              '</div>' +
            '</div></article>';
          }).join('') + '</div>'
        : '<div class="empty-state"><p>No saved enquiries yet.</p></div>';
    }

    return '<section class="section"><div class="container stack">' +
      '<div class="meta-row"><div><span class="eyebrow">Management</span><h2>Owner Admin Panel</h2></div>' +
      '<button type="button" class="btn btn-outline btn-sm" id="sync-supabase-header-btn"' + (ui.remoteSyncing ? ' disabled' : '') + '>' + (ui.remoteSyncing ? 'Syncing...' : 'Refresh Data') + '</button></div>' +
      tabs + body +
    '</div></section>';
  }

  // ---- Full-screen hotel-background post-booking confirmation ----
  function renderFullScreenBookingOverlay() {
    var existing = document.getElementById('booking-fullscreen-root');
    if (existing) existing.parentNode.removeChild(existing);
    if (!ui.bookingOverlay) {
      document.body.style.overflow = '';
      return;
    }

    var bk = ui.bookingOverlay;
    var waText = encodeURIComponent(buildWhatsAppBookingMessage(bk));
    var wrap = document.createElement('div');
    wrap.id = 'booking-fullscreen-root';
    wrap.className = 'awaiting-screen fullscreen-overlay';
    wrap.setAttribute('role', 'dialog');
    wrap.setAttribute('aria-modal', 'true');
    wrap.setAttribute('aria-label', 'Booking Request Submitted');
    wrap.innerHTML =
      '<img class="bg" src="./assets/images/img_hero_property.jpg" alt="" />' +
      '<div class="awaiting-scrim"></div>' +
      '<div class="awaiting-card">' +
        '<button type="button" class="overlay-close" id="overlay-close-btn" aria-label="Close">×</button>' +
        '<span class="eyebrow" style="margin-bottom:6px;">' + esc(SETTINGS.propertyName) + ' · Dehradun</span>' +
        '<div class="pulse-badge" aria-hidden="true">✓</div>' +
        '<h2>Booking Request Saved</h2>' +
        '<div class="ref-pill">REF: ' + esc(bk.bookingCode) + ' · Pending Host Approval</div>' +
        '<p class="thank-you-copy">' + esc(THANK_YOU_MESSAGE) + '</p>' +
        '<div class="overlay-contact-box">' +
          '<span class="overlay-label">HOTEL PHONE &amp; WHATSAPP</span>' +
          '<div class="phone-highlight">' + esc(SETTINGS.phone) + '</div>' +
          '<div class="row" style="justify-content:center;gap:10px;">' +
            '<a href="tel:+918420232024" class="btn btn-brass">Call Hotel</a>' +
            '<a href="https://wa.me/' + SETTINGS.whatsapp + '?text=' + waText + '" target="_blank" rel="noopener noreferrer" class="btn btn-outline-light">WhatsApp Us</a>' +
          '</div>' +
        '</div>' +
        '<div class="overlay-summary-box">' +
          '<div class="summary-total-row">' +
            '<span>Total Price</span>' +
            '<strong>' + formatInr(bk.totalAmount) + '</strong>' +
          '</div>' +
          '<div class="summary-line"><span>Guest</span><span>' + esc(bk.guestName) + '</span></div>' +
          '<div class="summary-line"><span>Room</span><span>' + esc(bk.roomName) + '</span></div>' +
          '<div class="summary-line"><span>Dates</span><span>' + esc(formatDisplayDate(bk.checkIn)) + ' → ' + esc(formatDisplayDate(bk.checkOut)) + '</span></div>' +
          '<div class="summary-line"><span>Stay</span><span>' + bk.nights + ' night(s) × ' + formatInr(bk.pricePerNight) + '</span></div>' +
          '<div class="summary-line"><span>Guests</span><span>' + bk.adults + ' Adult(s), ' + bk.children + ' Child(ren)</span></div>' +
          '<div class="summary-line"><span>Status</span><span>Pending · Unpaid</span></div>' +
        '</div>' +
        '<div class="row" style="justify-content:center;gap:10px;margin-top:16px;">' +
          '<a href="' + esc(SETTINGS.mapsUrl) + '" target="_blank" rel="noopener noreferrer" class="btn btn-outline-light btn-sm">Google Maps</a>' +
          '<button type="button" class="btn btn-outline-light btn-sm" id="overlay-my-bookings">My Bookings</button>' +
          '<button type="button" class="btn btn-primary btn-sm" id="overlay-done">Done</button>' +
        '</div>' +
      '</div>';

    document.body.appendChild(wrap);
    document.body.style.overflow = 'hidden';

    function closeOverlay() {
      ui.bookingOverlay = null;
      renderFullScreenBookingOverlay();
    }
    document.getElementById('overlay-close-btn').addEventListener('click', closeOverlay);
    document.getElementById('overlay-done').addEventListener('click', closeOverlay);
    document.getElementById('overlay-my-bookings').addEventListener('click', function () {
      closeOverlay();
      navigate('profile');
    });
  }

  function closeModal() {
    var root = document.getElementById('modal-root');
    if (root) root.innerHTML = '';
  }

  // ---- Booking Modal ----
  function openBookingModal(roomId) {
    var room = ROOMS.find(function (r) { return r.id === roomId; }) || ROOMS[0];
    var state = {
      roomId: room.id,
      checkIn: ui.checkIn,
      checkOut: ui.checkOut,
      adults: 1,
      children: 0
    };
    var root = document.getElementById('modal-root');
    root.innerHTML = '<div class="modal-backdrop" id="modal-bg"><div class="modal-panel" role="dialog" aria-modal="true" aria-labelledby="book-modal-title">' +
      '<div class="modal-head"><h3 id="book-modal-title">Book Your Stay</h3><button type="button" class="icon-close" id="modal-close" aria-label="Close">×</button></div>' +
      '<form id="booking-form" class="stack" novalidate>' +
        '<div class="field"><label for="bk-room">Select Room</label><select id="bk-room">' +
          ROOMS.map(function (r) { return '<option value="' + esc(r.id) + '"' + (r.id === state.roomId ? ' selected' : '') + '>' + esc(r.name) + ' · ' + formatInr(r.price) + '/night</option>'; }).join('') +
        '</select></div>' +
        '<div class="grid-2">' +
          '<div class="field"><label for="bk-in">Check-In</label><input id="bk-in" type="date" value="' + esc(state.checkIn) + '" required /></div>' +
          '<div class="field"><label for="bk-out">Check-Out</label><input id="bk-out" type="date" value="' + esc(state.checkOut) + '" required /></div>' +
        '</div>' +
        '<div class="grid-2">' +
          '<div class="stepper-box">' +
            '<div><span class="stepper-label">Adults</span><strong id="bk-adults-val">1</strong></div>' +
            '<div class="stepper-btns">' +
              '<button type="button" class="stepper-btn" id="bk-adults-dec" aria-label="Decrease adults">−</button>' +
              '<button type="button" class="stepper-btn" id="bk-adults-inc" aria-label="Increase adults">+</button>' +
            '</div>' +
          '</div>' +
          '<div class="stepper-box">' +
            '<div><span class="stepper-label">Children</span><strong id="bk-children-val">0</strong></div>' +
            '<div class="stepper-btns">' +
              '<button type="button" class="stepper-btn" id="bk-children-dec" aria-label="Decrease children">−</button>' +
              '<button type="button" class="stepper-btn" id="bk-children-inc" aria-label="Increase children">+</button>' +
            '</div>' +
          '</div>' +
        '</div>' +
        '<div class="field"><label for="bk-name">Full Name *</label><input id="bk-name" value="" placeholder="Your full name" required /></div>' +
        '<div class="grid-2">' +
          '<div class="field"><label for="bk-email">Email *</label><input id="bk-email" type="email" value="" placeholder="you@example.com" required /></div>' +
          '<div class="field"><label for="bk-phone">Phone / WhatsApp *</label><input id="bk-phone" type="tel" value="" placeholder="+91 98765 43210" required /></div>' +
        '</div>' +
        '<div class="field"><label for="bk-notes">Special Requests (optional)</label><textarea id="bk-notes" placeholder="Arrival time, extra pillow, meal preference..."></textarea></div>' +
        '<div class="price-summary-card" id="bk-price-card"></div>' +
        '<div class="form-error" id="bk-error"></div>' +
        '<div class="row" style="justify-content:flex-end;">' +
          '<button type="button" class="btn btn-outline" id="bk-cancel">Cancel</button>' +
          '<button type="submit" class="btn btn-primary">Confirm Booking Request</button>' +
        '</div>' +
      '</form>' +
    '</div></div>';

    function getCurrentRoom() {
      return ROOMS.find(function (r) { return r.id === state.roomId; }) || ROOMS[0];
    }

    function updateSummary() {
      var r = getCurrentRoom();
      var n = nightsBetween(state.checkIn, state.checkOut);
      var validN = n > 0 ? n : 0;
      var total = validN * r.price;
      var avail = validN > 0 && isRoomAvailable(r.id, state.checkIn, state.checkOut);
      var errEl = document.getElementById('bk-error');
      document.getElementById('bk-adults-val').textContent = String(state.adults);
      document.getElementById('bk-children-val').textContent = String(state.children);
      document.getElementById('bk-price-card').innerHTML =
        '<div class="meta-row"><span>' + formatInr(r.price) + ' × ' + validN + ' night(s)</span><strong>' + formatInr(total) + '</strong></div>' +
        '<small>Status starts as Pending / Unpaid until confirmed by host via call or WhatsApp.</small>';
      if (errEl) {
        if (validN < 1) errEl.textContent = 'Check-out date must be after check-in date.';
        else if (!avail) errEl.textContent = 'Selected dates are unavailable for ' + r.name + '.';
        else errEl.textContent = '';
      }
    }

    updateSummary();

    document.getElementById('modal-close').addEventListener('click', closeModal);
    document.getElementById('bk-cancel').addEventListener('click', closeModal);
    document.getElementById('modal-bg').addEventListener('click', function (e) { if (e.target.id === 'modal-bg') closeModal(); });
    document.getElementById('bk-room').addEventListener('change', function (e) { state.roomId = e.target.value; updateSummary(); });
    document.getElementById('bk-in').addEventListener('change', function (e) {
      state.checkIn = e.target.value;
      if (nightsBetween(state.checkIn, state.checkOut) <= 0) {
        state.checkOut = addDaysIso(state.checkIn, 1);
        document.getElementById('bk-out').value = state.checkOut;
      }
      updateSummary();
    });
    document.getElementById('bk-out').addEventListener('change', function (e) { state.checkOut = e.target.value; updateSummary(); });

    document.getElementById('bk-adults-dec').addEventListener('click', function () { if (state.adults > 1) { state.adults -= 1; updateSummary(); } });
    document.getElementById('bk-adults-inc').addEventListener('click', function () { var r = getCurrentRoom(); if (state.adults + state.children < r.capacity) { state.adults += 1; updateSummary(); } });
    document.getElementById('bk-children-dec').addEventListener('click', function () { if (state.children > 0) { state.children -= 1; updateSummary(); } });
    document.getElementById('bk-children-inc').addEventListener('click', function () { var r = getCurrentRoom(); if (state.adults + state.children < r.capacity) { state.children += 1; updateSummary(); } });

    document.getElementById('booking-form').addEventListener('submit', function (e) {
      e.preventDefault();
      var r = getCurrentRoom();
      var n = nightsBetween(state.checkIn, state.checkOut);
      var errEl = document.getElementById('bk-error');
      var name = (document.getElementById('bk-name').value || '').trim();
      var email = (document.getElementById('bk-email').value || '').trim();
      var phone = (document.getElementById('bk-phone').value || '').trim();
      var notes = (document.getElementById('bk-notes').value || '').trim();

      if (n < 1) { errEl.textContent = 'Check-out date must be after check-in date.'; return; }
      if (!isRoomAvailable(r.id, state.checkIn, state.checkOut)) { errEl.textContent = 'Selected dates are unavailable.'; return; }
      if (state.adults + state.children > r.capacity) { errEl.textContent = 'Guest count exceeds room capacity (' + r.capacity + ').'; return; }
      if (name.length < 2) { errEl.textContent = 'Please enter your full name.'; return; }
      if (!email || email.indexOf('@') < 0) { errEl.textContent = 'Please enter a valid email address.'; return; }
      if (phone.length < 8) { errEl.textContent = 'Please enter a valid phone number.'; return; }

      var booking = {
        id: 'bk_' + Date.now() + '_' + Math.random().toString(36).slice(2, 6),
        bookingCode: generateBookingCode(),
        userId: null,
        roomId: r.id,
        roomName: r.name,
        guestName: name,
        guestEmail: email,
        guestPhone: phone,
        checkIn: state.checkIn,
        checkOut: state.checkOut,
        nights: n,
        adults: state.adults,
        children: state.children,
        pricePerNight: r.price,
        totalAmount: n * r.price,
        specialRequests: notes,
        bookingStatus: 'Pending',
        paymentStatus: 'Unpaid',
        createdAt: Date.now()
      };
      var submitBtn = document.querySelector('#booking-form button[type="submit"]');
      var originalLabel = submitBtn ? submitBtn.textContent : 'Confirm Booking Request';
      var supabaseBridge = window.LiveInnSupabaseBookings || null;

      function finalizeBooking() {
        var list = getBookings();
        list.unshift(booking);
        saveBookings(list);
        ui.checkIn = state.checkIn;
        ui.checkOut = state.checkOut;
        ui.bookingOverlay = booking;
        closeModal();
        render();
        renderFullScreenBookingOverlay();
      }

      if (!supabaseBridge || !supabaseBridge.isConfigured()) {
        errEl.textContent = 'Supabase connection is not loaded yet. Please refresh and try again.';
        return;
      }

      errEl.textContent = '';
      if (submitBtn) {
        submitBtn.disabled = true;
        submitBtn.textContent = 'Saving booking...';
      }

      supabaseBridge.saveBooking(booking).then(function () {
        toast('Booking saved to Supabase! Ref: ' + booking.bookingCode);
        finalizeBooking();
      }).catch(function (err) {
        errEl.textContent = (err && err.message) ? err.message : 'Unable to save booking to Supabase.';
        if (submitBtn) {
          submitBtn.disabled = false;
          submitBtn.textContent = originalLabel;
        }
      });
    });
  }

  function printReceipt(bookingId) {
    var b = getBookings().find(function (x) { return x.id === bookingId; });
    if (!b) return;
    var win = window.open('', '_blank', 'width=640,height=720');
    if (!win) {
      toast('Please allow pop-ups to print your receipt.');
      return;
    }
    win.document.write(
      '<!doctype html><html><head><title>Receipt ' + esc(b.bookingCode) + '</title>' +
      '<style>body{font-family:Georgia,serif;padding:32px;color:#153023;}h1{margin:0 0 6px;}.box{border:1px solid #d8d0c3;padding:18px;border-radius:12px;margin-top:16px;}table{width:100%;border-collapse:collapse;}td{padding:8px 0;border-bottom:1px solid #eee;font-family:sans-serif;font-size:14px;}td:last-child{text-align:right;font-weight:600;}.total{font-size:18px;color:#1e4d38;}</style>' +
      '</head><body><h1>' + esc(SETTINGS.propertyName) + '</h1><p>' + esc(SETTINGS.address) + '<br/>Phone/WhatsApp: ' + esc(SETTINGS.phone) + '</p>' +
      '<div class="box"><table>' +
      '<tr><td>Reference</td><td>' + esc(b.bookingCode) + '</td></tr>' +
      '<tr><td>Guest</td><td>' + esc(b.guestName) + '</td></tr>' +
      '<tr><td>Room</td><td>' + esc(b.roomName) + '</td></tr>' +
      '<tr><td>Dates</td><td>' + esc(formatDisplayDate(b.checkIn)) + ' → ' + esc(formatDisplayDate(b.checkOut)) + ' (' + b.nights + ' nights)</td></tr>' +
      '<tr><td>Guests</td><td>' + b.adults + ' Adult(s), ' + b.children + ' Child(ren)</td></tr>' +
      '<tr><td>Status</td><td>' + esc(b.bookingStatus) + ' · ' + esc(b.paymentStatus) + '</td></tr>' +
      '<tr><td class="total">Total Price</td><td class="total">' + formatInr(b.totalAmount) + '</td></tr>' +
      '</table></div><p style="font-family:sans-serif;font-size:13px;margin-top:18px;">' + esc(THANK_YOU_MESSAGE) + '</p></body></html>'
    );
    win.document.close();
    win.print();
  }

  function exportBookingsCsv() {
    var rows = [['Booking Code', 'Guest Name', 'Email', 'Phone', 'Room', 'Check-In', 'Check-Out', 'Nights', 'Total INR', 'Booking Status', 'Payment Status']];
    getMergedAdminBookings().forEach(function (b) {
      rows.push([b.bookingCode, b.guestName, b.guestEmail, b.guestPhone, b.roomName, b.checkIn, b.checkOut, b.nights, b.totalAmount, b.bookingStatus, b.paymentStatus]);
    });
    var csv = rows.map(function (r) {
      return r.map(function (c) { return '"' + String(c == null ? '' : c).replace(/"/g, '""') + '"'; }).join(',');
    }).join('\n');
    var blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    var url = URL.createObjectURL(blob);
    var a = document.createElement('a');
    a.href = url;
    a.download = 'live_inn_stay_bookings.csv';
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  }

  function openLightbox(id) {
    var item = GALLERY.find(function (g) { return g.id === id; });
    if (!item) return;
    var root = document.getElementById('modal-root');
    root.innerHTML = '<div class="modal-backdrop" id="modal-bg"><div class="modal-panel lightbox" role="dialog" aria-modal="true">' +
      '<div class="modal-head"><h3 style="color:#f8f5ee;">' + esc(item.title) + '</h3><button type="button" class="icon-close" id="modal-close" aria-label="Close">×</button></div>' +
      '<img src="' + esc(item.image) + '" alt="' + esc(item.title) + '" style="width:100%;border-radius:12px;max-height:68vh;object-fit:cover;" />' +
      '<p style="margin-top:10px;color:#d6e1da;font-size:14px;">' + esc(item.caption) + '</p>' +
    '</div></div>';
    document.getElementById('modal-close').addEventListener('click', closeModal);
    document.getElementById('modal-bg').addEventListener('click', function (e) { if (e.target.id === 'modal-bg') closeModal(); });
  }

  function bindDynamicEvents() {
    var hs = document.getElementById('home-search-form');
    if (hs) {
      hs.addEventListener('submit', function (e) {
        e.preventDefault();
        var ci = document.getElementById('hs-in').value;
        var co = document.getElementById('hs-out').value;
        if (nightsBetween(ci, co) < 1) { toast('Check-out date must be after check-in date.'); return; }
        ui.checkIn = ci;
        ui.checkOut = co;
        ui.roomType = document.getElementById('hs-type').value;
        navigate('rooms');
      });
    }

    var rsQ = document.getElementById('rs-q');
    if (rsQ) rsQ.addEventListener('input', function (e) {
      ui.roomSearch = e.target.value;
      render();
      var el = document.getElementById('rs-q');
      if (el) { el.focus(); el.setSelectionRange(el.value.length, el.value.length); }
    });
    var rsIn = document.getElementById('rs-in');
    if (rsIn) rsIn.addEventListener('change', function (e) {
      ui.checkIn = e.target.value;
      if (nightsBetween(ui.checkIn, ui.checkOut) <= 0) ui.checkOut = addDaysIso(ui.checkIn, 1);
      render();
    });
    var rsOut = document.getElementById('rs-out');
    if (rsOut) rsOut.addEventListener('change', function (e) {
      if (nightsBetween(ui.checkIn, e.target.value) <= 0) {
        toast('Check-out date must be after check-in date.');
        e.target.value = ui.checkOut;
        return;
      }
      ui.checkOut = e.target.value;
      render();
    });

    var enqForm = document.getElementById('enquiry-form');
    if (enqForm) {
      enqForm.addEventListener('submit', function (e) {
        e.preventDefault();
        var name = (document.getElementById('enq-name').value || '').trim();
        var phone = (document.getElementById('enq-phone').value || '').trim();
        var msg = (document.getElementById('enq-msg').value || '').trim();
        if (name.length < 2 || msg.length < 5) {
          toast('Please enter your name and message.');
          return;
        }
        var enquiry = { id: 'enq_' + Date.now(), name: name, phone: phone, message: msg, createdAt: Date.now() };
        var list = getEnquiries();
        list.unshift(enquiry);
        saveEnquiries(list);
        var supabaseBridge = window.LiveInnSupabaseBookings || null;
        var submitBtn = enqForm.querySelector('button[type="submit"]');
        if (submitBtn) submitBtn.disabled = true;
        var finish = function (toastMsg) {
          document.getElementById('enq-msg').value = '';
          if (submitBtn) submitBtn.disabled = false;
          toast(toastMsg);
        };
        if (supabaseBridge && typeof supabaseBridge.saveEnquiry === 'function') {
          supabaseBridge.saveEnquiry(enquiry).then(function () {
            finish('Enquiry saved to Supabase! You can also message us on WhatsApp.');
          }).catch(function (err) {
            finish((err && err.message) ? err.message : 'Unable to save enquiry to Supabase.');
          });
        } else {
          finish('Enquiry saved. You can also send it via WhatsApp for instant reply.');
        }
      });
      var waBtn = document.getElementById('enq-wa-btn');
      if (waBtn) {
        waBtn.addEventListener('click', function () {
          var nm = (document.getElementById('enq-name').value || '').trim();
          var ph = (document.getElementById('enq-phone').value || '').trim();
          var msg = (document.getElementById('enq-msg').value || '').trim();
          var lines = ['Hello Live Inn Stay B&B!'];
          if (nm) lines.push('Name: ' + nm);
          if (ph) lines.push('Phone: ' + ph);
          lines.push(msg || 'I would like to enquire about booking a room.');
          window.open('https://wa.me/' + SETTINGS.whatsapp + '?text=' + encodeURIComponent(lines.join('\n')), '_blank', 'noopener,noreferrer');
        });
      }
    }

    var blockForm = document.getElementById('block-date-form');
    if (blockForm) {
      blockForm.addEventListener('submit', function (e) {
        e.preventDefault();
        var roomId = document.getElementById('bd-room').value;
        var date = document.getElementById('bd-date').value;
        if (!date) return;
        var list = getBlockedDates();
        if (!list.some(function (x) { return x.roomId === roomId && x.date === date; })) {
          list.push({ roomId: roomId, date: date });
          saveBlockedDates(list);
          toast('Blocked ' + formatDisplayDate(date));
          render();
        }
      });
    }

    var csvBtn = document.getElementById('export-csv-btn');
    if (csvBtn) csvBtn.addEventListener('click', exportBookingsCsv);

    var syncBtn = document.getElementById('sync-supabase-btn');
    if (syncBtn) syncBtn.addEventListener('click', function () { syncAdminSupabaseData(false); });
    var syncHdrBtn = document.getElementById('sync-supabase-header-btn');
    if (syncHdrBtn) syncHdrBtn.addEventListener('click', function () { syncAdminSupabaseData(false); });
  }

  function render() {
    var root = document.getElementById('app-root');
    if (!root) return;
    renderNavState();
    if (ui.route === 'home') root.innerHTML = renderHome();
    else if (ui.route === 'rooms') root.innerHTML = renderRooms();
    else if (ui.route === 'gallery') root.innerHTML = renderGallery();
    else if (ui.route === 'contact') root.innerHTML = renderContact();
    else if (ui.route === 'profile') root.innerHTML = renderProfile();
    else if (ui.route === 'admin') root.innerHTML = renderAdmin();
    else root.innerHTML = renderHome();
    bindDynamicEvents();
  }

  document.addEventListener('click', function (e) {
    var navEl = e.target.closest('[data-nav]');
    if (navEl) {
      e.preventDefault();
      navigate(navEl.getAttribute('data-nav'));
      return;
    }
    var bookBtn = e.target.closest('[data-book-room]');
    if (bookBtn && !bookBtn.disabled) {
      openBookingModal(bookBtn.getAttribute('data-book-room'));
      return;
    }
    var typeBtn = e.target.closest('[data-room-type]');
    if (typeBtn) { ui.roomType = typeBtn.getAttribute('data-room-type'); render(); return; }
    var galBtn = e.target.closest('[data-gal-cat]');
    if (galBtn) { ui.galleryCat = galBtn.getAttribute('data-gal-cat'); render(); return; }
    var lbBtn = e.target.closest('[data-lightbox]');
    if (lbBtn) { openLightbox(lbBtn.getAttribute('data-lightbox')); return; }
    var admTab = e.target.closest('[data-admin-tab]');
    if (admTab) { ui.adminTab = admTab.getAttribute('data-admin-tab'); render(); return; }
    var printBtn = e.target.closest('[data-print-booking]');
    if (printBtn) { printReceipt(printBtn.getAttribute('data-print-booking')); return; }
    var cancelBtn = e.target.closest('[data-cancel-booking]');
    if (cancelBtn) {
      var bid = cancelBtn.getAttribute('data-cancel-booking');
      var list = getBookings().map(function (b) {
        return b.id === bid ? Object.assign({}, b, { bookingStatus: 'Cancelled' }) : b;
      });
      saveBookings(list);
      toast('Booking cancelled.');
      render();
      return;
    }
    var admBkBtn = e.target.closest('[data-adm-bk]');
    if (admBkBtn) {
      var codeOrId = admBkBtn.getAttribute('data-adm-bk');
      var id = admBkBtn.getAttribute('data-adm-id') || codeOrId;
      var status = admBkBtn.getAttribute('data-status');
      var pay = admBkBtn.getAttribute('data-pay');
      var updated = getBookings().map(function (b) {
        return (b.id === id || b.bookingCode === codeOrId)
          ? Object.assign({}, b, { bookingStatus: status, paymentStatus: pay })
          : b;
      });
      saveBookings(updated);
      ui.remoteBookings = ui.remoteBookings.map(function (b) {
        return (b.id === id || b.bookingCode === codeOrId)
          ? Object.assign({}, b, { bookingStatus: status, paymentStatus: pay })
          : b;
      });
      render();
      var bridge = window.LiveInnSupabaseBookings || null;
      if (bridge && typeof bridge.updateBookingStatus === 'function' && codeOrId && codeOrId.indexOf('LI-') === 0) {
        bridge.updateBookingStatus(codeOrId, status, pay).then(function () {
          toast('Booking updated in Supabase: ' + status + ' / ' + pay);
        }).catch(function (err) {
          toast('Updated locally. Supabase warning: ' + ((err && err.message) ? err.message : 'blocked by policy'));
        });
      } else {
        toast('Booking updated: ' + status + ' / ' + pay);
      }
      return;
    }
    var unblockBtn = e.target.closest('[data-unblock-key]');
    if (unblockBtn) {
      var key = unblockBtn.getAttribute('data-unblock-key');
      saveBlockedDates(getBlockedDates().filter(function (x) { return (x.roomId + '|' + x.date) !== key; }));
      toast('Date unblocked.');
      render();
      return;
    }
    var delEnq = e.target.closest('[data-del-enq]');
    if (delEnq) {
      var eid = delEnq.getAttribute('data-del-enq');
      saveEnquiries(getEnquiries().filter(function (x) { return x.id !== eid; }));
      render();
      return;
    }
  });

  window.addEventListener('hashchange', function () {
    var h = (window.location.hash || '#home').slice(1);
    if (VALID_ROUTES.indexOf(h) >= 0 && h !== ui.route) {
      ui.route = h;
      ui.bookingOverlay = null;
      renderFullScreenBookingOverlay();
      render();
      if (ui.route === 'admin') {
        syncAdminSupabaseData(true);
      }
    }
  });

  document.addEventListener('keydown', function (e) {
    if (e.key === 'Escape') {
      if (ui.bookingOverlay) {
        ui.bookingOverlay = null;
        renderFullScreenBookingOverlay();
      } else {
        closeModal();
      }
    }
  });

  document.addEventListener('DOMContentLoaded', function () {
    var yr = document.getElementById('footer-year');
    if (yr) yr.textContent = String(new Date().getFullYear());
    var toggle = document.getElementById('menu-toggle');
    var nav = document.getElementById('site-nav');
    if (toggle && nav) {
      toggle.addEventListener('click', function () {
        var open = nav.classList.toggle('open');
        toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
      });
    }
    var initial = (window.location.hash || '#home').slice(1);
    ui.route = VALID_ROUTES.indexOf(initial) >= 0 ? initial : 'home';
    render();
    if (ui.route === 'admin') {
      syncAdminSupabaseData(true);
    }
  });
})();
