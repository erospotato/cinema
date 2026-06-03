# Cinema Booking System - Quick Reference Guide

## 🎬 User Booking Flow (Step by Step)

```
┌─────────────────────────────────────────────────────────────┐
│                    USER BOOKING FLOW                        │
└─────────────────────────────────────────────────────────────┘

STEP 1: BROWSE MOVIES
┌──────────────────────┐
│  /movies             │  Homepage with movie grid
│  or /                │  - Now Showing section
└──────────────────────┘  - Coming Soon section
        ↓                  - Click "View showtimes"
        
STEP 2: SELECT SHOWTIME
┌──────────────────────┐
│  /movies/{id}        │  Movie detail page
└──────────────────────┘  - Movie poster, info, description
        ↓                  - List of available showtimes
                           - Click "Choose seats"
        
STEP 3: PICK SEATS
┌──────────────────────┐
│  /book/{showtimeId}  │  Seat selection page
└──────────────────────┘  - Interactive seat map
        ↓                  - Real-time price calculation
                           - Standard & VIP seats
                           - Click "Confirm booking"
        
STEP 4: CONFIRM BOOKING
┌──────────────────────┐
│  POST /book/confirm  │  Backend processing:
└──────────────────────┘  ✅ Validate seat availability
        ↓                  ✅ Mark seats as BOOKED
                           ✅ Create Booking record
        
STEP 5: VIEW BOOKING
┌──────────────────────┐
│  /my-bookings        │  Bookings list page
└──────────────────────┘  - Show all user's bookings
                           - Can cancel CONFIRMED bookings
```

---

## 🎫 Seat Selection Interface

```
┌─ SEAT TOOLBAR ──────────────────────────────────┐
│  3 selected | Standard $10 · VIP $15 · Total $35 │
│                        [Confirm booking →]       │
└─────────────────────────────────────────────────┘

              ┌─ SCREEN ─┐

    A1  A2  A3  A4  A5  [Standard: $10 each]
    B1  B2  B3  B4  B5  [Standard: $10 each]
    C1  C2  C3  C4  C5  [VIP: $15 each]

    ✓ A1 (Selected - Standard)
    ✓ A2 (Selected - Standard)
    ✓ C1 (Selected - VIP)
    ✗ B3 (Booked - Cannot select)
    ○ A3 (Available - Click to select)
```

---

## 🔐 Authentication & Roles

```
┌─ LOGIN FLOW ─────────────┐
│  /login                  │
│  └─ Enter email & pass   │
│  └─ Spring Security      │
│  └─ Redirect to /movies  │
└──────────────────────────┘

┌─ USER ROLE ───────────────┐
│  Can access:              │
│  ✓ /movies                │
│  ✓ /movies/{id}           │
│  ✓ /book/{showtimeId}     │
│  ✓ /book/confirm          │
│  ✓ /my-bookings           │
│  ✓ /profile               │
│  ✗ /admin/**              │
└───────────────────────────┘

┌─ ADMIN ROLE ──────────────┐
│  Can access:              │
│  ✓ All USER endpoints     │
│  ✓ /admin/**              │
│  ✓ All management pages   │
└───────────────────────────┘
```

---

## 📋 Admin Dashboard Features

```
┌─ ADMIN NAVIGATION ─────────────────┐
│  🎬 Cinema System                  │
│  ├─ Dashboard (stats)              │
│  ├─ Movies (CRUD)                  │
│  ├─ Halls (CRUD)                   │
│  ├─ Showtimes (CRUD)               │
│  ├─ Bookings (view + cancel)       │
│  └─ Users (view + delete)          │
└────────────────────────────────────┘

DASHBOARD METRICS:
┌──────────────┬──────────────┬──────────────┬──────────────┐
│ Revenue      │ Bookings     │ Movies       │ Users        │
│ $4,250.00    │ 127          │ 24           │ 89           │
└──────────────┴──────────────┴──────────────┴──────────────┘
```

---

## 🎯 Data Model Overview

```
USER
├─ id
├─ name
├─ email
├─ password (hashed)
├─ role (ADMIN | USER)
└─ loyaltyPoints

MOVIE
├─ id
├─ title
├─ genre
├─ durationMinutes
├─ description
├─ posterUrl
└─ status (SHOWING | COMING_SOON | ARCHIVED)

HALL
├─ id
├─ name
├─ rows (e.g., 10)
├─ cols (e.g., 15)
└─ seats (auto-generated)

SEAT
├─ id
├─ code (e.g., "A1")
├─ type (STANDARD | VIP)
├─ status (AVAILABLE | BOOKED)
└─ hall_id

SHOWTIME
├─ id
├─ movie_id
├─ hall_id
├─ dateTime
├─ price (standard)
└─ vipPrice

BOOKING
├─ id
├─ user_id
├─ showtime_id
├─ seats (list)
├─ totalPrice
├─ status (CONFIRMED | CANCELLED)
└─ bookedAt (timestamp)
```

---

## 🎨 UI Theme

```
COLORS:
  Background:   #07080c (almost black)
  Panels:       #151922 (dark gray)
  Text:         #f8fafc (light gray)
  Muted:        #a7b0bf (medium gray)
  Accent:       #f4c95d (gold)
  Success:      #45c486 (green)
  Danger:       #df334a (red)

COMPONENTS:
  Buttons:      Gold background with black text
  Cards:        Dark background with border
  Forms:        Dark inputs with focus highlight
  Tables:       Striped rows with hover effect
  Badges:       Small colored tags for status

RESPONSIVE:
  Desktop:      Full grid layout
  Tablet:       2-3 column layout
  Mobile:       Single column, stacked layout
```

---

## 📞 Common Endpoints Quick Map

```
PUBLIC (No Auth)
├─ GET / ........................ Home
├─ GET /movies .................. Movie list
├─ GET /movies/{id} ............ Movie details
├─ GET /login ................... Login page
├─ POST /login .................. Process login
├─ GET /register ................ Register page
├─ POST /register ............... Create user
├─ POST /logout ................. Logout
└─ GET /error ................... Error page

USER (Authenticated)
├─ GET /book/{showtimeId} ....... Seat selection
├─ POST /book/confirm ........... Confirm booking
├─ GET /my-bookings ............ Bookings list
├─ POST /my-bookings/cancel/{id}  Cancel booking
├─ GET /profile ................. Profile page
└─ POST /profile ................ Update profile

ADMIN (Admin Role)
├─ GET /admin/dashboard ......... Stats
├─ GET /admin/movies ........... Movie list
├─ POST /admin/movies/save ....... Save movie
├─ GET /admin/halls ............ Hall list
├─ POST /admin/halls/save ....... Save hall
├─ GET /admin/showtimes ........ Showtime list
├─ POST /admin/showtimes/save ... Save showtime
├─ GET /admin/bookings ........ Booking list
├─ POST /admin/bookings/{id}/cancel  Cancel booking
├─ GET /admin/users ........... User list
└─ POST /admin/users/{id}/delete .... Delete user
```

---

## ✅ Verification Checklist

Before deploying, verify:

```
□ Database connection working
□ User can register and login
□ User can browse movies
□ User can view movie details and showtimes
□ User can select seats
□ Real-time price calculation works
□ Booking confirmation successful
□ Seats marked as booked
□ Loyalty points awarded
□ User can view bookings
□ User can cancel bookings
□ Cancelled bookings release seats
□ Admin can access dashboard
□ Admin can create/edit/delete movies
□ Admin can create/edit/delete halls
□ Admin can create/edit/delete showtimes
□ Admin can view and cancel bookings
□ Admin can view and delete users
□ Error page displays for 404, 500, etc.
□ CSS styling is consistent across all pages
□ Responsive design works on mobile
□ Security is properly configured
```

---

## 🚀 Quick Start Commands

```bash
# Build the project
./mvnw clean package

# Run the application
java -jar target/cinema-booking-1.0.0.jar

# Access the application
# http://localhost:8080

# Test accounts (if seeded):
# Admin: admin@cinema.com / admin123
# User: user@cinema.com / user123
```

---

## 💡 Tips & Tricks

```
BOOKING FLOW:
  1. Users don't need to login to browse movies
  2. Login required only for booking
  3. Can cancel bookings anytime (status must be CONFIRMED)
  4. Loyalty points cannot be redeemed (for future feature)

SEAT SELECTION:
  - Last row of each hall is automatically VIP
  - Seats are auto-generated when hall is created
  - Booked seats appear faded and cannot be selected
  - Price updates in real-time as seats are selected

ADMIN OPERATIONS:
  - Deleting hall also deletes all its seats
  - Deleting movie doesn't cascade (consider orders)
  - Cancelling booking releases seats back to AVAILABLE
  - Revenue calculated only from CONFIRMED bookings

SECURITY:
  - Only ADMIN can access /admin/**
  - Users can only cancel their own bookings
  - Admin can cancel any booking
  - Passwords are hashed with BCrypt
```

---

## 📱 Mobile Experience

```
Mobile users can:
✓ View movies in single column
✓ Select showtimes with large touch targets
✓ Pick seats with responsive layout
✓ Manage bookings
✓ Update profile

Responsive breakpoints:
- Desktop: Full features
- Tablet: 2-column layout
- Mobile: 1-column, stacked layout
```

---

## 🎓 Learning Resources

The system demonstrates:
- ✅ Spring Boot 3.2 with Spring Security
- ✅ Spring Data JPA with MySQL
- ✅ Thymeleaf templating
- ✅ MVC architecture
- ✅ Role-based authorization
- ✅ Transaction management
- ✅ RESTful design patterns
- ✅ Responsive web design
- ✅ Form handling and validation
- ✅ Error handling and custom error pages

---

**Last Updated**: June 3, 2026  
**Status**: ✅ Production Ready
