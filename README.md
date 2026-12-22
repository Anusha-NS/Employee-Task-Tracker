
# Employee Task Tracker

## Project Overview

A simple full-stack web application that allows employees to register, login, and manage their daily tasks with real-time dashboard counts. 
The project is split into two separate projects: a standalone REST API backend and a Spring MVC/JSP frontend.

## Technologies Used

- **Backend:** Java 21, Spring Boot, Spring Security, Spring Data MongoDB, Swagger UI
- **Frontend:** JSP, JSTL, HTML5, CSS3, Vanilla JavaScript, Fetch API
- **Database:** MongoDB
- **Build Tool:** Maven

## Features

- Employee registration, login, and logout with BCrypt password encryption.
- Session-based authentication with CSRF protection.
- Dashboard with task summary cards (Total, Pending, In Progress, Completed).
- Add, edit, view, and delete tasks (with custom confirmation modal).
- Status filtering, column-wise search, pagination, and Excel (CSV) export.
- Global loading spinner and custom toast notifications.
- Swagger UI for testing REST APIs.

## Screenshots

## Screenshots

### Registration Page

![Registration Page](screenshots/register.png)

### Login Page

![Login Page](screenshots/login.png)

### Dashboard

![Dashboard](screenshots/dashboard.png)

### Add Task

![Add Task](screenshots/add-task.png)

### My Tasks

![My Tasks](screenshots/my-tasks.png)

## Demo Video

[Watch Demo Video](https://youtu.be/Opp7xCVoIsY)

## Installation Instructions

1. **Prerequisites:** Java 21, MongoDB Community Server, and Eclipse (or Maven).

2. **Start MongoDB:** Run MongoDB on `localhost:27017` (database: `EmployeeTaskTracker`).

3. **Clone the repository:**

   ```bash
   git clone YOUR_REPO_URL_HERE
   ```

4. **Run the Backend (`employee-task-api`):**
   - Import the project into Eclipse as an Existing Maven Project.
   - Run `EmployeeTaskApiApplication.java`.
   - Backend runs on port `8081`.
   - Swagger UI: http://localhost:8081/swagger-ui.html

5. **Run the Frontend (`employee-task-web`):**
   - Import the project into Eclipse as an Existing Maven Project.
   - Run `EmployeeTaskWebApplication.java`.
   - Frontend runs on port `8080`.
   - Open http://localhost:8080/login in your browser.
