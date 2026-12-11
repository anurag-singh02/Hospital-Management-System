🏥 Hospital Management System

A Java-based desktop application developed using Java Swing, JDBC and MySQL to manage essential hospital operations through a graphical user interface.

📌 Project Overview

The Hospital Management System is designed to simplify hospital management activities by providing an organised platform for handling patient records, doctor information, appointments and billing operations.

🛠️ Technologies Used

- Java
- Java Swing
- JDBC (Java Database Connectivity)
- MySQL
- MySQL Workbench
- Visual Studio Code

📂 Project Modules

1. Patient Management
2. Doctor Management
3. Appointment Management
4. Billing Management

✨ Features

- Add, view, update and delete patient records.
- Manage doctor information.
- Book, update, cancel and search appointments.
- Generate and manage patient bills.
- Connect the application with a MySQL database.
- Store patient records permanently in MySQL.

🗄️ Database Information

Database Name: "hospital_db"

Database: MySQL

The application uses JDBC to communicate with the MySQL database.

⚙️ Requirements

- JDK 21 or compatible Java version.
- MySQL Server.
- MySQL Connector/J.
- Visual Studio Code (recommended).

🚀 How to Run

1. Install JDK and MySQL Server.
2. Clone or download this repository.
3. Open the project in Visual Studio Code.
4. Create the MySQL database named "hospital_db".
5. Configure the "HOSPITAL_DB_PASSWORD" environment variable with your MySQL password.
6. Ensure the MySQL Connector/J library is available in the "lib" folder.
7. Run "Main.java".

🔐 Database Security

Database credentials are managed using environment variables rather than hardcoded passwords.

The MySQL password is stored in the local environment variable:

"HOSPITAL_DB_PASSWORD"

Never share or upload your database password.

👨‍💻 Developed By

Anurag Singh
BCA Student