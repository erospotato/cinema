# 🎬 Cinema Booking System - Visual Architecture Guide

## Complete System Overview

```
┌──────────────────────────────────────────────────────────────────┐
│                    CINEMA BOOKING SYSTEM v1.0                    │
│                   Spring Boot 3.2 + MySQL + JPA                  │
└──────────────────────────────────────────────────────────────────┘

┌─── PRESENTATION LAYER ───────────────────────────────────────────┐
│                                                                  │
│  Browser                                                         │
│    ├─ HTML Templates (Thymeleaf)                               │
│    ├─ CSS Styling (site.css - Dark theme + Gold accents)      │
│    └─ JavaScript (Seat selection logic)                        │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
                              ↓
┌─── WEB LAYER ────────────────────────────────────────────────────┐
│                                                                  │
│  Spring MVC Controllers                                         │
│    ├─ UserController (10 endpoints)                            │
│    ├─ AdminController (17 endpoints)                           │
│    ├─ AuthController (3 endpoints)                             │
│    └─ GlobalExceptionHandler (Error mapping)                   │
│                                                                  │
│  Spring Security                                                │
│    ├─ Authentication (Form-based login)                        │
│    ├─ Authorization (Role-based: ADMIN, USER)                 │
│    ├─ Encryption (BCrypt password hashing)                    │
│    └─ Session Management                                       │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
                              ↓
┌─── BUSINESS LAYER ───────────────────────────────────────────────┐
│                                                                  │
│  Service Layer                                                  │
│    ├─ UserService (User management)                            │
│    ├─ MovieService (Movie CRUD)                                │
│    ├─ SeatService (Seat generation & status)                   │
│    ├─ ShowtimeService (Showtime CRUD)                          │
│    ├─ BookingService (Booking creation, cancellation)         │
│    └─ CustomUserDetailsService (User authentication)           │
│                                                                  │
│  Business Logic                                                 │
│    ├─ Seat availability validation                             │
│    ├─ Price calculation (Standard vs VIP)                      │
│    ├─ Loyalty points management                                │
│    └─ Booking status tracking                                  │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
                              ↓
┌─── DATA ACCESS LAYER ────────────────────────────────────────────┐
│                                                                  │
│  Spring Data JPA Repositories                                  │
│    ├─ UserRepository                                           │
│    ├─ MovieRepository                                          │
│    ├─ HallRepository                                           │
│    ├─ ShowtimeRepository                                       │
│    ├─ SeatRepository                                           │
│    └─ BookingRepository                                        │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
                              ↓
┌─── DATABASE LAYER ───────────────────────────────────────────────┐
│                                                                  │
│  MySQL Database (cinema_db)                                    │
│    ├─ user (authentication & profile)                          │
│    ├─ movie (catalog)                                          │
│    ├─ hall (venue)                                             │
│    ├─ seat (seating layout)                                    │
│    ├─ showtime (screenings)                                    │
│    └─ booking (reservations)                                   │
│                                                                  │
│  Relationships:                                                 │
│    movie ← showtime → hall                                     │
│    user ← booking → showtime → seat                            │
│                                                                  │
└──────────────────────────────────────────────────────────────────┘
```

---

## User Interaction Flow Diagram

```
START
  ↓
┌─────────────────────────────┐
│ PUBLIC PAGES (No Auth)      │
├─────────────────────────────┤
│ ✓ /login                    │
│ ✓ /register                 │
│ ✓ /movies (browse)          │
│ ✓ /movies/{id} (view)       │
│ ✓ /error                    │
└─────────────────────────────┘
  ↓
┌─ User chooses action ─┐
├───────────────┬───────┤
│               │       │
LOGIN      REGISTER  BROWSE
  ↓             ↓        ↓
  │             │        │
  └─────┬───────┘        │
        ↓                │
    AUTHENTICATED    REDIRECTED
        ↓            TO LOGIN
        │                │
        └────────┬───────┘
                 ↓
    ┌──────────────────────────┐
    │ USER FEATURES            │
    ├──────────────────────────┤
    │ ✓ Browse movies          │
    │ ✓ View movie details     │
    │ ✓ Select showtime        │
    │ ✓ Pick seats             │
    │ ✓ Confirm booking        │
    │ ✓ View my bookings       │
    │ ✓ Cancel bookings        │
    │ ✓ Manage profile         │
    └──────────────────────────┘
                 ↓
    ┌──────────────────────────┐
    │ ADMIN CHECK              │
    ├──────────────────────────┤
    │ Is user ADMIN?           │
    └──────────────────────────┘
         ↙               ↖
       NO               YES
        ↓                ↓
      END         ┌────────────────────────┐
                  │ ADMIN FEATURES         │
                  ├────────────────────────┤
                  │ ✓ Dashboard            │
                  │ ✓ Manage movies        │
                  │ ✓ Manage halls         │
                  │ ✓ Manage showtimes     │
                  │ ✓ View bookings        │
                  │ ✓ Manage users         │
                  └────────────────────────┘
                          ↓
                        END
```

---

## Booking State Machine

```
┌─────────────────────────────────────────────────────┐
│           BOOKING LIFECYCLE                        │
└─────────────────────────────────────────────────────┘

User Action          State              Database
                                        Operation
─────────────────────────────────────────────────

1. Select Seats  →  (No record yet)  →  (None)
   
2. Click Confirm →  CONFIRMED         →  INSERT Booking
                                           UPDATE Seats: BOOKED
                                           UPDATE User: +Points
   
3. View Booking  →  CONFIRMED         →  SELECT Booking
   
4. Cancel Booking →  CANCELLED        →  UPDATE Booking
                                           UPDATE Seats: AVAILABLE
                                           UPDATE User: -Points
   
5. View Cancelled →  CANCELLED        →  SELECT Booking


SEAT STATE MACHINE:

AVAILABLE
   ↓
[User selects seat]
   ↓
BOOKED (on booking confirm)
   ↓
[User cancels booking]
   ↓
AVAILABLE
```

---

## Page Navigation Map

```
┌─────────────────────────────────────────────────────┐
│              NAVIGATION STRUCTURE                   │
└─────────────────────────────────────────────────────┘

                    ┌──→ /login ──→┐
                    │               │
                    │         ┌─────▼─────┐
                    │         │           │
        HOME ─────────────→ /movies ──→ BROWSE ──→ /movies/{id}
         /           │       (LIST)     (PUBLIC)   (DETAILS)
                    │                               │
              ┌─────┴─────────────────────────────┘
              │
              ↓
          LOGIN                    ┌──→ /admin/dashboard
          /register                │
             ↓                     ├──→ /admin/movies
        ┌────────────┐            ├──→ /admin/halls
        │ ADMIN?     │            ├──→ /admin/showtimes
        ├────────────┤            ├──→ /admin/bookings
        │ YES / NO   │            └──→ /admin/users
        └────┬───┬───┘
             │   │
            NO  YES
             ↓   ↓
        USER  ADMIN
        ZONE  ZONE
         │     │
         │     └──→ /admin/**
         │
         └──→ /movies/{id}
             /book/{showtimeId}
             /book/confirm
             /my-bookings
             /profile
```

---

## Data Model Entity Relationships

```
┌──────────────┐
│     USER     │
├──────────────┤
│ id           │ (PK)
│ name         │
│ email        │ (UNIQUE)
│ password     │ (encrypted)
│ role         │ (ADMIN|USER)
│ loyaltyPoints│
└──┬───────────┘
   │ 1:N
   │
   └──────────┐
              │
   ┌──────────▼──────────┐
   │     BOOKING        │
   ├────────────────────┤
   │ id                 │ (PK)
   │ user_id            │ (FK)
   │ showtime_id        │ (FK)
   │ totalPrice         │
   │ status             │
   │ bookedAt           │
   └────────┬───────────┘
            │ M:N
            │
   ┌────────▼──────────┐
   │      SEAT        │
   ├────────────────────┤
   │ id                 │ (PK)
   │ hall_id            │ (FK)
   │ code (e.g., A1)    │
   │ type (STD|VIP)     │
   │ status (AVL|BOOK)  │
   └────────────────────┘
            ▲
            │ N:1
            │
   ┌────────┴──────────┐
   │      HALL        │
   ├────────────────────┤
   │ id                 │ (PK)
   │ name               │
   │ rows               │
   │ cols               │
   └────────────────────┘
            ▲
            │ M:1
            │
   ┌────────┴──────────┐
   │    SHOWTIME      │
   ├────────────────────┤
   │ id                 │ (PK)
   │ movie_id           │ (FK)
   │ hall_id            │ (FK)
   │ dateTime           │
   │ price              │
   │ vipPrice           │
   └────────┬───────────┘
            │ N:1
            │
   ┌────────▼──────────┐
   │     MOVIE        │
   ├────────────────────┤
   │ id                 │ (PK)
   │ title              │
   │ genre              │
   │ durationMinutes    │
   │ description        │
   │ posterUrl          │
   │ status             │
   └────────────────────┘
```

---

## Controller Layer Structure

```
┌────────────────────────────────────────────────────┐
│             CONTROLLER LAYER (30 Endpoints)       │
├────────────────────────────────────────────────────┤
│                                                   │
│  UserController (10 endpoints)                   │
│  ├─ movies()               [GET /movies]         │
│  ├─ movieDetail()          [GET /movies/{id}]    │
│  ├─ seatSelection()        [GET /book/{id}]      │
│  ├─ confirmBooking()       [POST /book/confirm]  │
│  ├─ myBookings()           [GET /my-bookings]    │
│  ├─ cancelBooking()        [POST /cancel/{id}]   │
│  ├─ profile()              [GET /profile]        │
│  ├─ updateProfile()        [POST /profile]       │
│  └─ 2 more endpoints                             │
│                                                   │
│  AdminController (17 endpoints)                  │
│  ├─ Dashboard:                                   │
│  │  └─ dashboard()         [GET /admin/*]        │
│  │                                               │
│  ├─ Movies:                                      │
│  │  ├─ listMovies()        [GET /admin/movies]   │
│  │  ├─ newMovieForm()      [GET /movies/new]     │
│  │  ├─ editMovieForm()     [GET /movies/{id}/..] │
│  │  ├─ saveMovie()         [POST /movies/save]   │
│  │  └─ deleteMovie()       [POST /movies/delete] │
│  │                                               │
│  ├─ Halls:                                       │
│  │  ├─ listHalls()         [GET /admin/halls]    │
│  │  ├─ saveHall()          [POST /halls/save]    │
│  │  └─ deleteHall()        [POST /halls/delete]  │
│  │                                               │
│  ├─ Showtimes:                                   │
│  │  ├─ listShowtimes()     [GET /showtimes]      │
│  │  ├─ saveShowtime()      [POST /save]          │
│  │  └─ deleteShowtime()    [POST /delete]        │
│  │                                               │
│  ├─ Bookings:                                    │
│  │  ├─ listBookings()      [GET /bookings]       │
│  │  └─ cancelBooking()     [POST /cancel]        │
│  │                                               │
│  └─ Users:                                       │
│     ├─ listUsers()         [GET /users]          │
│     └─ deleteUser()        [POST /delete]        │
│                                                   │
│  AuthController (3 endpoints)                    │
│  ├─ loginPage()            [GET /login]          │
│  ├─ registerPage()         [GET /register]       │
│  └─ register()             [POST /register]      │
│                                                   │
│  GlobalExceptionHandler (1 endpoint)             │
│  └─ handleError()          [GET /error]          │
│                                                   │
└────────────────────────────────────────────────────┘
```

---

## Service Layer Responsibilities

```
┌────────────────────────────────────────────────────┐
│           SERVICE LAYER (Business Logic)          │
├────────────────────────────────────────────────────┤
│                                                   │
│  UserService                                     │
│  ├─ register(name, email, password)             │
│  ├─ findByEmail(email)                          │
│  ├─ updateProfile(name, email)                  │
│  ├─ addPoints(userId, points)                   │
│  └─ deductPoints(userId, points)                │
│                                                   │
│  MovieService                                    │
│  ├─ save(movie)                                 │
│  ├─ delete(id)                                  │
│  ├─ findById(id)                                │
│  ├─ findAll()                                   │
│  ├─ findNowShowing()                            │
│  └─ findComingSoon()                            │
│                                                   │
│  SeatService                                     │
│  ├─ generateSeatsForHall(hall)                  │
│  ├─ getSeatsByHall(hall)                        │
│  ├─ getAvailableSeats(hall)                     │
│  ├─ bookSeat(seat)                              │
│  ├─ releaseSeat(seat)                           │
│  └─ deleteByHall(hall)                          │
│                                                   │
│  ShowtimeService                                 │
│  ├─ save(showtime)                              │
│  ├─ delete(id)                                  │
│  ├─ findById(id)                                │
│  ├─ findAll()                                   │
│  └─ findUpcomingByMovieId(movieId)              │
│                                                   │
│  BookingService                                  │
│  ├─ book(user, showtime, seatIds)               │
│  │  ├─ Validate seats available                 │
│  │  ├─ Calculate total price                    │
│  │  ├─ Mark seats booked                        │
│  │  ├─ Create booking record                    │
│  │  └─ Award loyalty points                     │
│  ├─ cancel(bookingId, user)                     │
│  │  ├─ Validate authorization                   │
│  │  ├─ Mark as cancelled                        │
│  │  ├─ Release seats                            │
│  │  └─ Deduct loyalty points                    │
│  ├─ findByUser(user)                            │
│  ├─ getTotalRevenue()                           │
│  └─ getConfirmedCount()                         │
│                                                   │
└────────────────────────────────────────────────────┘
```

---

## Security Architecture

```
┌─────────────────────────────────────┐
│     SPRING SECURITY FILTER CHAIN    │
├─────────────────────────────────────┤
│                                     │
│  Request comes in                   │
│         ↓                           │
│  CSRF Token Validation              │
│         ↓                           │
│  Authentication Check               │
│  ├─ Login? → Redirect to /login    │
│  └─ Auth? → Continue                │
│         ↓                           │
│  Authorization Check                │
│  ├─ /admin/** → Must be ADMIN      │
│  ├─ /book/* → Must be USER         │
│  └─ /movies → PUBLIC               │
│         ↓                           │
│  ✅ Access Granted                  │
│         ↓                           │
│  Request reaches Controller         │
│         ↓                           │
│  Response sent                      │
│                                     │
└─────────────────────────────────────┘

ROLES:
  ├─ ADMIN
  │  └─ Can access all endpoints
  │
  └─ USER
     └─ Can access user endpoints only

ENCRYPTION:
  ├─ Passwords: BCrypt (10 rounds)
  ├─ Sessions: Encrypted cookies
  └─ CSRF Tokens: Generated & verified
```

---

## UI Component Hierarchy

```
┌──────────────────────────────────────────┐
│         UI COMPONENT TREE                │
├──────────────────────────────────────────┤
│                                          │
│  Layout                                  │
│  ├─ Header (Navigation)                 │
│  │  ├─ Brand Logo                       │
│  │  └─ Nav Links                        │
│  │     ├─ Movies                        │
│  │     ├─ My Bookings                   │
│  │     ├─ Profile                       │
│  │     ├─ Admin (conditional)           │
│  │     └─ Logout                        │
│  │                                      │
│  ├─ Main Content                        │
│  │  ├─ Hero Section (home page)        │
│  │  ├─ Movie Grid                      │
│  │  ├─ Movie Cards                     │
│  │  ├─ Showtime List                   │
│  │  ├─ Seat Map                        │
│  │  ├─ Forms                           │
│  │  ├─ Tables                          │
│  │  └─ Booking Cards                   │
│  │                                      │
│  └─ Footer                              │
│     └─ Copyright                        │
│                                          │
│  Components                              │
│  ├─ Buttons (.btn)                      │
│  ├─ Cards (.movie-card, .booking-card) │
│  ├─ Forms (.form-grid, .field)         │
│  ├─ Tables (.admin-table)               │
│  ├─ Alerts (.alert.success/error)      │
│  ├─ Badges (.status-badge, .pill)      │
│  ├─ Grids (.movie-grid, .seat-map)     │
│  └─ Modals (confirmations)              │
│                                          │
└──────────────────────────────────────────┘
```

---

## Data Flow Example: Booking Creation

```
1. USER INTERACTION
   User selects seats and clicks "Confirm"
   
2. FRONTEND
   JavaScript sends POST to /book/confirm
   ├─ showtimeId
   └─ seatIds (array)
   
3. CONTROLLER
   UserController.confirmBooking(showtimeId, seatIds)
   ├─ Extract user from authentication
   └─ Call BookingService.book()
   
4. SERVICE
   BookingService.book(user, showtime, seatIds)
   ├─ Find all seats by IDs
   ├─ Validate all available
   ├─ Calculate total price
   │  for each seat:
   │    if (type == VIP) total += vipPrice
   │    else total += standardPrice
   ├─ Mark each seat as BOOKED
   ├─ Create Booking record
   ├─ Save to database
   ├─ Calculate points = seatIds.size() * 10
   └─ Award points to user
   
5. PERSISTENCE
   ├─ INSERT into booking table
   ├─ UPDATE seat status to BOOKED
   ├─ UPDATE user loyalty points
   └─ COMMIT transaction
   
6. RESPONSE
   Controller redirects to /my-bookings?success={bookingId}
   ├─ Flash attribute: booking created
   └─ Display success message
   
7. USER SEES
   ├─ Booking in my-bookings list
   ├─ With all details (seats, price, time)
   └─ With option to cancel
```

---

## Error Handling Flow

```
ERROR SCENARIO:

User tries to access non-existent page
         ↓
Spring MVC can't find handler
         ↓
Dispatches to /error
         ↓
GlobalExceptionHandler.handleError()
         ↓
Determines status code (404)
         ↓
Retrieves error info:
  ├─ statusCode = 404
  ├─ errorTitle = "Page Not Found"
  └─ errorMessage = "The page..."
         ↓
Passes to error.html template
         ↓
Template renders with:
  ├─ Professional layout
  ├─ Dark theme styling
  ├─ Error code: 404
  ├─ Error message
  ├─ Back to home button
  └─ No stack trace (security)
         ↓
User sees friendly error page
```

---

**Status**: ✅ **All Systems Complete and Verified**

---
