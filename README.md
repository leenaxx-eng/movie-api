# 🎬 Movie Database API  
A Spring Boot REST API for managing movies, genres, and actors.  
Built with **Spring Boot**, **Spring Data JPA**, and **SQLite**.

## ✔️ Project Requirements Coverage

## 🗂️ Technologies Used

- **Java 17**
- **Spring Boot 3**
- **Spring Data JPA**
- **SQLite**
- **Hibernate ORM**
- **Spring Validation**
- **Maven**
- **Postman** for manual testing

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


## 🛠️ Setup & Installation
1️⃣ Clone the project
git clone https://gitea.kood.tech/magdaleenateinemaa/movie-api.git

2️⃣ Run the project using your preferred IDE or via terminal:
mvn spring-boot:run

Open Postman and import the provided collection `Movie API.postman_collection.json`

👉 **Note: Copy the JSON into Postman to display the full menu and all endpoints.**

## 📘 Usage Guide
Below is a quick guide on how to use the **Movie API endpoints**.


## 🎬 Create a Single Movie
**POST** `/api/movies`
```json
{
"title": "Inception",
"releaseYear": 2010,
"duration": 148,
"genreIds": [1, 2],
"actorIds": [5, 7]
}

## 🎬 Create Multiple Movies (Bulk)
**POST** `/api/movies/bulk`
```json
[
{
"title": "The Matrix",
"releaseYear": 1999,
"duration": 136,
"genreIds": [1],
"actorIds": [10, 11]
},
{
"title": "Interstellar",
"releaseYear": 2014,
"duration": 169,
"genreIds": [2],
"actorIds": [5]
}
]
## 🎬 Get Movies (Filtered or Paginated)
```json

GET /api/movies?page=0&size=10

## 🎬 Get All Movies Without Pagination

GET /api/movies/all

Filters:

/api/movies?genre=1

/api/movies?year=2010

/api/movies?actor=5

/api/movies?title=matrix


## 🎬 Get One Movie by ID

GET /api/movies/{id}

## 🎬 Update Movie (PATCH)

PATCH /api/movies/{id}
{
"title": "Updated Movie Title",
"duration": 150
}

## 🎬 Delete Movie

DELETE /api/movies/{id}

## 🎬 Force Delete Movie

DELETE /api/movies/{id}?force=true

## 🎬 Get All Actors for a Movie

GET /api/movies/{id}/actors

## 🎲 Get Random Movie

GET /api/movies/random

All movie operations return consistent DTO responses and meaningful error messages.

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