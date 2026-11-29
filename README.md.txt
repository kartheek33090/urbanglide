# UrbanGlide Mobility

## Real-Time Urban Ride Dispatch & Mobility Orchestration System

UrbanGlide is a real-time ride-hailing backend system developed using
Spring Boot microservices.

The system is designed to match passengers with nearby drivers,
manage ride states, and process digital payments.

## Microservices

- Eureka Server
- API Gateway
- Auth Service
- Driver Service
- Ride Service
- Payment Service

## Technology Stack

- Java 17
- Spring Boot
- Spring Cloud
- Spring Data JPA
- PostgreSQL
- JWT
- Eureka Service Discovery
- API Gateway
- OpenFeign
- Maven
- Postman

## Service Ports

| Service | Port |
|---|---:|
| Eureka Server | 8761 |
| API Gateway | 8000 |
| Auth Service | 8001 |
| Ride Service | 8002 |
| Driver Service | 8003 |
| Payment Service | 8004 |

## Databases

| Service | Database |
|---|---|
| Auth Service | urbanglide_auth |
| Ride Service | urbanglide_ride |
| Driver Service | urbanglide_driver |
| Payment Service | urbanglide_payment |

## Architecture

Client requests are routed through the API Gateway.

Eureka provides service discovery between microservices.

JWT provides authentication.

Ride Service manages ride bookings and ride status.

Driver Service manages driver information and availability.

Payment Service processes ride payments.

## Main Flow

Passenger
→ API Gateway
→ Auth Service

Passenger
→ API Gateway
→ Ride Service
→ Driver Service

Completed Ride
→ Payment Service

## Current Development Status

- [x] Eureka Server
- [x] API Gateway
- [x] Auth Service
- [x] Driver Service
- [x] Ride Service
- [x] Payment Service
- [ ] JWT validation across services
- [ ] Ride-to-Driver communication
- [ ] Ride-to-Payment communication
- [ ] API Gateway routing
- [ ] Load balancing
- [ ] Complete Postman testing
- [ ] Deployment