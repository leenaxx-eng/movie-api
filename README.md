# 🎬 Movie Database API  
A Spring Boot REST API for managing movies, genres, and actors.  
Built with **Spring Boot**, **Spring Data JPA**, and **SQLite**.

## ✔️ Project Requirements Coverage

### Core Functionality
- [x] Entities: Movie, Genre, Actor
- [x] Many-to-Many relationships between Genre–Movie and Actor–Movie
- [x] CRUD endpoints for all entities
- [x] Filtering:
  - Movies by genre
  - Movies by release year
  - Movies by actor
  - Actors by name 
  - Movies by title search
- [x] PATCH support for partial updates
- [x] SQLite database configuration
- [x] Global exception handling
- [x] Validation using Bean Validation
- [x] Force-delete logic for entities with relationships

### Extra Requirements
- [x] Pagination support
- [x] Search by movie title
- [x] Additional bonus features (see Bonus section)

### Testing
- [x] Postman collection with all CRUD + filters
- [x] Error case testing (invalid data, non-existing IDs, relationship delete constraints)


## 🗂️ Technologies Used

- **Java 17**
- **Spring Boot 3**
- **Spring Data JPA**
- **SQLite**
- **Hibernate ORM**
- **Spring Validation**
- **Maven**
- **Postman** for manual testing


## 🛠️ Setup & Installation
1️⃣ Clone the project
git clone https://gitea.kood.tech/magdaleenateinemaa/movie-api.git
cd movie-api

Base URL
http://localhost:8081/api

Open Postman and import the provided collection `Movie API.postman_collection.json`

## 🎁 Bonus Features
1. Bulk Movie Creation

Allows creating multiple movies in a single request.

Endpoint:
POST /api/movies(genres/actors)/bulk

This makes it easy to quickly insert sample data and test relationships between movies, genres, and actors.

2. Random Movie Endpoint

Returns a random movie from the database.

Endpoint:
GET /api/movies/random

Useful for testing, demos, and generating quick suggestions without filtering.