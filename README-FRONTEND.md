# UrbanGlide — integrated web application

This project combines the supplied Spring Boot microservices with a React/Vite front end.

## Front-end features
- Passenger: public passenger registration/sign-in, fare preview, ride booking, and own ride history.
- Driver: assigned rides only, driver profile, and sequential ride status updates (`DRIVER_ARRIVED` → `IN_PROGRESS` → `COMPLETED`).
- Admin: all rides, driver directory, all payment records, and driver account/profile creation.
- Uses the backend JWT token and existing gateway routes. The UI hides role-inappropriate views; the backend remains the authority for access control.

## Run locally

1. Start PostgreSQL and create the databases configured in each service's `application.properties`.
2. Start Eureka (`8761`), then auth (`8001`), ride (`8002`), driver (`8003`), payment (`8004`), and API gateway (`8000`).
3. In a terminal:
   ```bash
   cd frontend
   npm install
   cp .env.example .env
   npm run dev
   ```
4. Open the Vite URL shown in the terminal (normally `http://localhost:5173`).

The Vite development proxy forwards `/api/*` to `http://localhost:8000/*`. For a deployed front end, set `VITE_API_BASE_URL` to the deployed API gateway URL and configure CORS on the gateway for the front-end origin.

## API mapping

| Feature | Gateway endpoint |
|---|---|
| Register passenger | `POST /auth-service/auth/register` |
| Sign in | `POST /auth-service/auth/login` |
| Admin creates driver login | `POST /auth-service/auth/create-driver` |
| Create driver profile | `POST /driver-service/drivers` |
| Passenger books ride | `POST /ride-service/rides` |
| Passenger ride history | `GET /ride-service/rides/my-rides` |
| Driver assigned rides | `GET /ride-service/rides/my-assigned-rides` |
| Driver profile | `GET /driver-service/drivers/me` |
| Admin all rides | `GET /ride-service/rides` |
| Admin all drivers | `GET /driver-service/drivers` |
| Admin all payments | `GET /payment-service/payments` |
| Admin assign driver | `PUT /ride-service/rides/{rideId}/driver/{driverId}` |
| Driver update status | `PUT /ride-service/rides/{rideId}/status?status=...` |

## Important backend notes

- The supplied auth service always creates `PASSENGER` accounts through public registration. Driver accounts are created by an authenticated admin. Admin setup uses the `admin.setup-key` configured in auth-service.
- Ride fare is calculated by the backend at ₹50 base + ₹12/km. The UI's fare preview is informational.
- Driver creation is a two-step operation: create the auth user, read its generated Auth User ID from the response, then create the driver profile with that `authUserId`.
- Existing service configs contain local database credentials and signing/internal keys. Replace these with environment-specific secrets before deployment. Do not commit production secrets.
- The supplied payment-service currently has no Spring Security/JWT filter configuration, unlike the auth, driver and ride services. The front end only exposes payment records to admins, but **that UI restriction alone does not secure the payment API**. Add server-side authentication/authorization to payment-service before deploying it.
- The driver service's availability update endpoint is intended for internal service calls using the internal service key. The UI does not call it directly.
