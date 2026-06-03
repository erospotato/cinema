# Cinema Booking System - Complete Mapping Verification Report
**Generated**: June 3, 2026 | **Status**: ✅ All mappings verified and configured

---

## 📋 TABLE OF CONTENTS
1. [Authentication Flow](#authentication-flow)
2. [Public Endpoints](#public-endpoints)
3. [User Booking Flow](#user-booking-flow)
4. [Admin Endpoints](#admin-endpoints)
5. [Error Handling](#error-handling)
6. [Security Configuration](#security-configuration)
7. [User Interface Summary](#user-interface-summary)

---

## 🔐 Authentication Flow

### Authentication Endpoints
| Method | Endpoint | Handler | Template | Purpose |
|--------|----------|---------|----------|---------|
| GET | `/login` | `AuthController.loginPage()` | `auth/login.html` | Login page |
| POST | `/login` | Spring Security | - | Process login (auto-handled) |
| GET | `/register` | `AuthController.registerPage()` | `auth/register.html` | Registration page |
| POST | `/register` | `AuthController.register()` | - | Create new user account |
| POST | `/logout` | Spring Security | - | Logout (redirects to login) |

### Security Configuration (SecurityConfig.java)
```
✅ BCrypt Password Encoder enabled
✅ DAO Authentication Provider configured
✅ Role-based authorization (ADMIN, USER)
✅ Form login with custom success/failure URLs
✅ CSRF protection enabled by default
```

**Protected Endpoints**:
- `/admin/**` → requires ADMIN role
- `/book/**` → requires USER authentication
- `/my-bookings/**` → requires USER authentication
- `/profile` → requires USER authentication

**Public Endpoints**:
- `/` → accessible to all
- `/movies` → accessible to all
- `/movies/{id}` → accessible to all
- `/register` → accessible to all
- `/login` → accessible to all
- `/css/**`, `/js/**`, `/images/**` → static resources

---

## 🌐 Public Endpoints (No Login Required)

### Movies Listing
| Endpoint | Handler | Template | Purpose |
|----------|---------|----------|---------|
| `GET /` | `UserController.movies()` | `user/home.html` | Home page with all movies |
| `GET /movies` | `UserController.movies()` | `user/home.html` | Movies listing page |

**Home Page Features**:
- ✅ Now Showing section (movies with status = "SHOWING")
- ✅ Coming Soon section (movies with status = "COMING_SOON")
- ✅ Movie cards with poster, genre, duration, description
- ✅ "View showtimes" button for each movie
- ✅ Responsive grid layout
- ✅ "Browse current releases, choose your showtime, and reserve seats in a few clicks"

---

## 🎬 User Booking Flow (Complete Journey)

### Step 1: Movie Selection
**URL**: `/movies` or `/`  
**Handler**: `UserController.movies()`  
**Template**: `user/home.html`  

**What Happens**:
```
1. Fetch nowShowing movies (status = SHOWING)
2. Fetch comingSoon movies (status = COMING_SOON)
3. Display in two sections with movie cards
4. User clicks "View showtimes" button
```

**UI Elements**:
- Movie card with poster image
- Genre and duration pills
- Description preview
- Gold button: "View showtimes"

---

### Step 2: Showtime Selection
**URL**: `/movies/{id}`  
**Handler**: `UserController.movieDetail(Long id, Model model)`  
**Template**: `user/movie-detail.html`  

**What Happens**:
```
1. Fetch movie by ID
2. Fetch all upcoming showtimes for this movie
3. Display movie details + list of showtimes
4. User selects a showtime to proceed to seat selection
```

**UI Elements**:
- Movie poster (left sidebar)
- Movie title, genre, duration, description
- Showtime list showing:
  - Date & time (formatted as "yyyy-MM-dd HH:mm")
  - Hall name
  - Standard price
  - VIP price
  - Gold "Choose seats" button for each showtime

**Data Structure**:
```
Showtime {
  id: Long
  movie: Movie
  hall: Hall (with name, rows, columns)
  dateTime: LocalDateTime
  price: double (standard seat price)
  vipPrice: double (VIP seat price)
}
```

---

### Step 3: Seat Selection
**URL**: `/book/{showtimeId}`  
**Handler**: `UserController.seatSelection(Long showtimeId, Model model)`  
**Template**: `user/seat-selection.html`  

**What Happens**:
```
1. Fetch showtime by ID
2. Fetch all seats for the showtime's hall
3. Display seat map with booking interface
4. User selects seats (checkboxes)
5. JavaScript calculates total price in real-time
6. User confirms booking
```

**UI Elements**:
- Sticky toolbar showing:
  - Number of selected seats
  - Price breakdown (Standard $ + VIP $)
  - Total price (calculated dynamically)
  - Gold "Confirm booking" button
  
- "Screen" header (at top of seat map)

- Seat Map:
  - Grid layout with seats arranged by row (A, B, C...) and column (1, 2, 3...)
  - Each seat shows:
    - Code (e.g., "A1", "B5")
    - Type (STANDARD or VIP)
    - Checkbox for selection
  - Available seats: clickable with visible border
  - Booked seats: faded out, disabled, not selectable
  - Selected seats: highlighted in gold background

**Seat Features**:
```javascript
- Real-time price calculation
- Differentiation between Standard and VIP seats
- Cannot select already booked seats
- Display total for selected seats
- Based on seat.type: Standard or VIP pricing applied
```

**Data Structure**:
```
Seat {
  id: Long
  code: String (e.g., "A1" - derived from rowLabel + number)
  type: SeatType (STANDARD | VIP)
  status: SeatStatus (AVAILABLE | BOOKED)
  hall: Hall
}

Seats are auto-generated when hall is created:
- Last row = VIP seats
- Other rows = Standard seats
```

---

### Step 4: Booking Confirmation
**URL**: `/book/confirm`  
**Method**: POST  
**Handler**: `UserController.confirmBooking(...)`  
**Redirect**: `/my-bookings?success={bookingId}`  

**What Happens**:
```
1. Validate all selected seats are still available
2. Calculate total price based on seat types
3. Mark seats as BOOKED
4. Create Booking record with:
   - User (from @AuthenticationPrincipal)
   - Showtime
   - Selected seats
   - Total price
   - Status = CONFIRMED
5. Award loyalty points (10 points per seat)
6. Redirect to My Bookings with success message
```

**Booking Validation**:
```
✅ All seats must be available (not booked)
✅ User must be authenticated
✅ Seats are marked BOOKED before saving
✅ Loyalty points awarded automatically
```

---

## 🎟️ User Account Features

### My Bookings
**URL**: `/my-bookings`  
**Handler**: `UserController.myBookings(UserDetails ud, Model model)`  
**Template**: `user/my-bookings.html`  

**What Happens**:
```
1. Fetch current user
2. Get all bookings for this user (ordered by booking date DESC)
3. Display booking cards with details
4. Show cancellation option (only for CONFIRMED bookings)
```

**Booking Card Shows**:
- Movie title
- Showtime date & time
- Hall name
- Selected seat codes (comma-separated)
- Total price
- Booking status (CONFIRMED, CANCELLED)
- Cancel button (if CONFIRMED)

**Booking Cancellation**:
```
POST /my-bookings/cancel/{bookingId}
- Mark booking as CANCELLED
- Release all seats (mark as AVAILABLE)
- Deduct loyalty points
- Show success message
```

---

### User Profile
**URL**: `/profile`  
**Handler**: `UserController.profile(UserDetails ud, Model model)`  
**Template**: `user/profile.html`  

**What Happens**:
```
1. Fetch current user
2. Display user information:
   - Name
   - Email
   - Loyalty points balance
3. Allow user to update name and email
```

**Update Profile**:
```
POST /profile
- Verify current user
- Update name and email
- Show success/error message
- Redirect back to profile
```

---

## 👨‍💼 Admin Endpoints

### Admin Dashboard
**URL**: `/admin/` or `/admin/dashboard`  
**Handler**: `AdminController.dashboard(Model model)`  
**Template**: `admin/dashboard.html`  

**Displays**:
- Total Revenue (from confirmed bookings)
- Total Bookings (confirmed count)
- Total Movies (count)
- Total Users (count)

---

### Movie Management
| Endpoint | Method | Handler | Template | Purpose |
|----------|--------|---------|----------|---------|
| `/admin/movies` | GET | `listMovies()` | `admin/movies.html` | List all movies |
| `/admin/movies/new` | GET | `newMovieForm()` | `admin/movie-form.html` | New movie form |
| `/admin/movies/{id}/edit` | GET | `editMovieForm(id)` | `admin/movie-form.html` | Edit movie form |
| `/admin/movies/save` | POST | `saveMovie(...)` | - | Create/update movie |
| `/admin/movies/{id}/delete` | POST | `deleteMovie(id)` | - | Delete movie |

**Movie Form Fields**:
- Title (required)
- Genre (required)
- Duration in minutes (required)
- Poster URL (optional)
- Description (optional)
- Status (SHOWING, COMING_SOON, ARCHIVED)

---

### Hall Management
| Endpoint | Method | Handler | Template | Purpose |
|----------|--------|---------|----------|---------|
| `/admin/halls` | GET | `listHalls()` | `admin/halls.html` | List all halls |
| `/admin/halls/save` | POST | `saveHall(...)` | - | Create/update hall |
| `/admin/halls/{id}/delete` | POST | `deleteHall(id)` | - | Delete hall |

**Hall Form Fields**:
- Name (e.g., "Main Hall", "VIP Lounge")
- Rows (e.g., 10)
- Columns (e.g., 15)
- Total seats = rows × columns

**Auto-generation**:
- When hall is created, seats are auto-generated
- Last row = VIP seats
- Other rows = Standard seats

---

### Showtime Management
| Endpoint | Method | Handler | Template | Purpose |
|----------|--------|---------|----------|---------|
| `/admin/showtimes` | GET | `listShowtimes()` | `admin/showtimes.html` | List all showtimes |
| `/admin/showtimes/save` | POST | `saveShowtime(...)` | - | Create showtime |
| `/admin/showtimes/{id}/delete` | POST | `deleteShowtime(id)` | - | Delete showtime |

**Showtime Form Fields**:
- Movie (dropdown)
- Hall (dropdown)
- Date & Time (datetime-local input)
- Regular Price (double)
- VIP Price (double)

---

### Booking Management
| Endpoint | Method | Handler | Template | Purpose |
|----------|--------|---------|----------|---------|
| `/admin/bookings` | GET | `listBookings()` | `admin/bookings.html` | List all bookings |
| `/admin/bookings/{id}/cancel` | POST | `cancelBooking(id)` | - | Cancel booking |

**Booking List Shows**:
- Booking ID
- Customer email
- Movie title
- Total price
- Booking status
- Cancel button (for CONFIRMED only)

---

### User Management
| Endpoint | Method | Handler | Template | Purpose |
|----------|--------|---------|----------|---------|
| `/admin/users` | GET | `listUsers()` | `admin/users.html` | List all users |
| `/admin/users/{id}/delete` | POST | `deleteUser(id)` | - | Delete user |

**User List Shows**:
- Name
- Email
- Role (USER, ADMIN)
- Loyalty points
- Delete button

---

## 🚨 Error Handling

### Global Exception Handler
**Class**: `GlobalExceptionHandler.java`  
**Implements**: `ErrorController`  

**Error Mapping**:
| Status Code | Title | Message |
|-------------|-------|---------|
| 400 | Bad Request | The request was invalid or malformed. |
| 403 | Access Denied | You don't have permission to access this resource. |
| 404 | Page Not Found | The page you're looking for doesn't exist. It might have been moved or deleted. |
| 500 | Server Error | Something went wrong on our end. Please try again later. |

**Features**:
```
✅ Endpoint: GET /error
✅ Template: error.html
✅ Shows error code, title, and message
✅ Professional dark theme with gold accents
✅ Navigation back to home
✅ Hides stack traces from users (security best practice)
```

**Application Properties**:
```properties
server.error.path=/error
server.error.include-stacktrace=never
server.error.include-message=always
```

---

## 🔒 Security Configuration Summary

### Authentication & Authorization
```
✅ BCrypt password encryption
✅ Role-based access control (ADMIN, USER)
✅ Form-based login
✅ CSRF protection enabled
✅ Session management enabled
```

### Role Permissions
```
ADMIN Role:
  - /admin/** (all admin endpoints)
  - Cancel any booking

USER Role:
  - /movies, /movies/{id}
  - /book/** (seat selection)
  - /my-bookings
  - /profile
  - Cancel own bookings only

PUBLIC (No Auth):
  - / (home)
  - /movies
  - /movies/{id} (view only)
  - /login
  - /register
  - /css/**, /js/**, /images/**
  - /error
```

---

## 🎨 User Interface Summary

### Navigation Headers
All pages have consistent navigation:
```html
<header>
  <a href="/movies">Home</a>
  <a href="/movies">Movies</a>
  <a href="/my-bookings">My bookings</a>
  <a href="/profile">Profile</a>
  <a href="/admin/dashboard" sec:authorize="hasRole('ADMIN')">Admin</a>
  <button onclick="logout()">Logout</button>
</header>
```

### Styling System
- **Theme**: Dark mode with gold accents
- **Primary Colors**:
  - Background: `#07080c`
  - Panels: `#10131a`, `#151922`
  - Text: `#f8fafc` (light)
  - Muted: `#a7b0bf`
  - Accent (Gold): `#f4c95d`
  - Red (Danger): `#df334a`
  - Green (Success): `#45c486`

### Component Library
```
✅ Buttons (.btn, .btn.primary, .btn.secondary, .btn.danger)
✅ Cards (.movie-card, .booking-card, .panel)
✅ Forms (.form-grid, .field, input styling)
✅ Tables (.admin-table with hover effects)
✅ Alerts (.alert.success, .alert.error)
✅ Badges (.status-badge, .pill, .role-badge)
✅ Grids (.movie-grid, .seat-map, .stats-grid)
✅ Responsive layout (@media queries)
```

---

## ✅ Verification Checklist

### Controllers
```
✅ UserController - 10 endpoints for user operations
✅ AdminController - 17 endpoints for admin operations
✅ AuthController - 3 endpoints for authentication
✅ GlobalExceptionHandler - Error mapping
```

### Templates
```
✅ user/home.html - Movie listing with hero section
✅ user/movie-detail.html - Movie details + showtimes
✅ user/seat-selection.html - Interactive seat map
✅ user/my-bookings.html - User's bookings
✅ user/profile.html - User profile
✅ admin/dashboard.html - Stats and metrics
✅ admin/movies.html - Movie list + table
✅ admin/halls.html - Hall list + form
✅ admin/showtimes.html - Showtime list + form
✅ admin/bookings.html - Booking list + actions
✅ admin/users.html - User list + actions
✅ admin/movie-form.html - Movie creation/edit form
✅ auth/login.html - Login form
✅ auth/register.html - Registration form
✅ error.html - Error page
```

### Key Features
```
✅ User can select movie → showtime → seats → confirm booking
✅ Real-time price calculation in seat selection
✅ Seat status tracking (AVAILABLE, BOOKED)
✅ Loyalty points system (10 per seat)
✅ Booking cancellation with seat release
✅ Admin dashboard with statistics
✅ Error handling with custom error page
✅ Role-based access control
✅ Responsive design for all screen sizes
✅ Professional dark theme UI
```

---

## 🎯 Complete User Journey Example

```
1. User visits /
   → See home page with "Now Showing" movies
   
2. User clicks "View showtimes" on a movie
   → Redirected to /movies/{id}
   → See movie details and list of showtimes
   
3. User clicks "Choose seats" on a showtime
   → Redirected to /book/{showtimeId}
   → See interactive seat map
   → Select seats (real-time price update)
   
4. User clicks "Confirm booking"
   → POST to /book/confirm
   → Seats marked as BOOKED
   → Loyalty points awarded
   → Redirected to /my-bookings?success={id}
   
5. User can view booking or cancel it
   → /my-bookings - see all bookings
   → Can cancel CONFIRMED bookings
   → When cancelled: seats released, points deducted
   
6. User can manage profile
   → /profile - view/edit name and email
   
7. Admin can manage everything
   → /admin/dashboard - see statistics
   → /admin/movies - create/edit/delete movies
   → /admin/halls - create/edit/delete halls
   → /admin/showtimes - create/edit/delete showtimes
   → /admin/bookings - view and cancel bookings
   → /admin/users - view and delete users
```

---

## 📝 Summary

✅ **All mappings are correctly configured**
✅ **User booking flow is complete (movie → showtime → seat → confirm)**
✅ **All templates have proper styling and interfaces**
✅ **Security is properly configured with role-based access**
✅ **Error handling is implemented globally**
✅ **Admin can manage all entities**
✅ **Users can browse, book, and manage their bookings**
✅ **Real-time calculations for seat selection**
✅ **Responsive design for all screen sizes**

---

**Status**: 🟢 **READY FOR DEPLOYMENT**

All controllers are working, all templates exist, all mappings are configured, and the complete user booking flow is implemented.
