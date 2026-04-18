#  MiniBlog — Application Web Spring Boot

A full-stack blogging platform built with Spring Boot, Thymeleaf, and MySQL.  
Developed as part of a JEE course project .

---

## 🎯 Why I Built This

This project wasn't just an assignment — it was my way of **actually understanding how web applications work** from the inside out.

Before this, frameworks like Spring felt like magic. I didn't understand how a form submission becomes a database entry, how objects relate to each other in a real database, or how the same data can be served both as an HTML page and as a JSON API.

Building MiniBlog forced me to think through all of it:
- How does a request travel from the browser to the database and back?
- How do you model real-world relationships (users, posts, comments, reactions) in code?
- What does "separation of concerns" actually mean in practice?
- Why do we have controllers, services, and repositories instead of just putting everything in one place?

Every bug I hit and fixed taught me something. Every concept that confused me in class became clear once I had to implement it myself.

---

## 📌 Features

- 🔐 Session-based authentication (register / login / logout)
- 📝 Create, edit, and delete **Articles**
- 🎬 Create and embed **YouTube Video Posts**
- 💬 Comment on posts
- ❤️ React to posts (Like, Love, Haha, Wow, Sad, Angry)
- 👤 Personal profile page to manage your own posts
- 🏷️ Tag system for posts
- 🌐 REST API endpoints (testable via Postman)

---

## 🗂️ Project Structure

```
src/main/java/org/example/miniblog/
│
├── dao/
│   ├── entities/        → JPA Entities (User, Post, Article, VideoPost, Comment, Tag, Reaction, Profile)
│   └── repositories/    → Spring Data JPA Repositories
│
├── service/             → Business logic (interfaces + implementations)
│
├── web/                 → Controllers
│   ├── AuthController        → Login / Register / Logout
│   ├── PostController        → MVC (Thymeleaf pages)
│   ├── RestPostController    → REST API for posts
│   └── RestUserController    → REST API for users
│
└── MiniBlogApplication.java  → Entry point
```

---

## 🧩 Entity Relationships

| Relation | Description |
|---|---|
| `User` → `Profile` | OneToOne — each user has one profile |
| `User` → `Post` | OneToMany — a user can write many posts |
| `Post` → `Comment` | OneToMany — a post can have many comments |
| `Comment` → `User` | ManyToOne — a comment belongs to a user |
| `Post` ↔ `Tag` | ManyToMany — posts can have multiple tags |
| `User` + `Post` → `Reaction` | Association class — type (LIKE/LOVE/HAHA...) + date |
| `Post` → `Article` / `VideoPost` | Inheritance (JOINED strategy) |

---

## ⚙️ Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.2 |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL |
| Frontend | Thymeleaf, HTML/CSS |
| Build tool | Maven |
| Testing API | Postman |

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- MySQL
- Maven

### 1. Clone the repository
```bash
git clone https://github.com/S4kil7/miniblog.git
cd miniblog
```

### 2. Create the database
```sql
CREATE DATABASE miniblog_db;
```

### 3. Configure `application.properties`
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/miniblog_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### 4. Run the application
```bash
mvn spring-boot:run
```

### 5. Open in browser
```
http://localhost:8080
```

---

## 🌐 REST API Endpoints

### Users
| Method | URL | Description |
|---|---|---|
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| POST | `/api/users` | Create a user |
| PUT | `/api/users/{id}` | Update a user |
| DELETE | `/api/users/{id}` | Delete a user |

### Posts
| Method | URL | Description |
|---|---|---|
| GET | `/api/posts` | Get all posts |
| GET | `/api/posts/{id}` | Get post by ID |
| POST | `/api/posts` | Create a post |
| PUT | `/api/posts/{id}` | Update a post |
| DELETE | `/api/posts/{id}` | Delete a post |
| GET | `/api/posts/{id}/comments` | Get comments of a post |
| POST | `/api/posts/{id}/comments` | Add a comment |
| POST | `/api/posts/{id}/react` | React to a post |
| DELETE | `/api/posts/{id}/react` | Remove reaction |

---

## 📚 What I Learned

- How **Spring IoC and Dependency Injection** work in practice — why `@Autowired` exists and what problem it solves
- How to model **real database relationships** with JPA (`@OneToMany`, `@ManyToMany`, `@OneToOne`, inheritance)
- The difference between a **Controller, a Service, and a Repository** — and why mixing them is a bad idea
- How **Thymeleaf** connects server-side data to HTML templates
- How the same backend can serve both **HTML pages and a JSON REST API** simultaneously
- How **HTTP sessions** work for authentication without a security framework
- How **Git and GitHub** fit into a real development workflow

---

## Author
Salaheddine souadi
GitHub: [@S4kil7](https://github.com/S4kil7)
