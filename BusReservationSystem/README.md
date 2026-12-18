<div align="center">

# 🚌 Bus Ticket Reservation System

**A console-based bus booking application (like RedBus) built with Java, JDBC and MySQL**

![Java](https://img.shields.io/badge/Java-17+-orange?logo=openjdk)
![MySQL](https://img.shields.io/badge/Database-MySQL-blue?logo=mysql)
![JDBC](https://img.shields.io/badge/Connectivity-JDBC-green)
![OOP](https://img.shields.io/badge/Concepts-OOP-purple)

</div>

---

## 📌 About the Project
A simple command-line application where users can search buses, book tickets, view tickets and cancel them.
All data is stored in a **MySQL** database and accessed with **JDBC**. The code follows **OOP principles** and a simple
layered structure (Model → DAO → Main).

## ✨ Features

### 👤 User (customer)
| # | Feature | Description |
|---|---------|-------------|
| 1 | Register / Login | Create an account and log in securely (password stored as SHA-256 hash) |
| 2 | View & search buses | Filter by source, destination and date |
| 3 | Book ticket | Stores passenger details, reduces available seats |
| 4 | My bookings / View ticket | See only your own tickets |
| 5 | Cancel ticket | Cancels your booking and gives seats back |

### 🛠️ Admin (bus operator)
| # | Feature | Description |
|---|---------|-------------|
| 1 | Add bus | Adds a new bus (route, date, time, seats, fare) |
| 2 | View all buses | See the bus list |

> Role separation: an **admin cannot book tickets** and a **user cannot add buses**. Each role gets its own menu after login.
> Admins can only be created directly in the database, never from the console.

### 🔑 Default logins (from `schema.sql`)
| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| User | `user1` | `user123` |

## 🛠️ Tech Stack
- **Language:** Java (JDK 17 or above)
- **Database:** MySQL
- **Connectivity:** JDBC (MySQL Connector/J)
- **IDE:** Visual Studio Code
- **Version control:** Git & GitHub

## 🧠 OOP Concepts Used
- **Encapsulation** – private fields with getters in `Bus`, `Booking`, `Person`
- **Inheritance** – `Passenger extends Person`
- **Composition** – `Booking` has a `Passenger`
- **Polymorphism** – `toString()` overridden in `Bus` and `Booking`
- **Abstraction / Separation of concerns** – DAO classes hide all SQL from `Main`

## 📁 Project Structure
```
BusReservationSystem/
├── database/
│   └── schema.sql          # tables + sample data
├── lib/
│   └── mysql-connector-j-x.x.x.jar   # JDBC driver (you add this)
├── src/
│   ├── Main.java           # console menu
│   ├── model/              # Person, Passenger, Bus, Booking, User
│   ├── dao/                # BusDAO, BookingDAO, UserDAO (JDBC code)
│   └── util/               # DBConnection, PasswordUtil
├── .gitignore
└── README.md
```

## 🗄️ Database Design
```
users (user_id PK, name, username UNIQUE, password(hash), phone, role)
        │ 1
        │ N
bookings ...  (each booking belongs to one user and one bus)

buses (bus_id PK, bus_name, source, destination, travel_date, departure_time,
       total_seats, available_seats, price)
        │ 1
        │
        │ N
bookings (booking_id PK, bus_id FK, passenger_name, age, gender, phone,
          seats_booked, total_amount, status, booking_time)
```

## 🚀 How to Run

### 1. Prerequisites
- JDK 17+ → check with `java -version`
- MySQL Server + MySQL Workbench (or command line)
- VS Code with **Extension Pack for Java**
- [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (choose *Platform Independent* and extract the `.jar`)

### 2. Clone the repository
```bash
git clone https://github.com/<your-username>/BusReservationSystem.git
cd BusReservationSystem
code .
```

### 3. Create the database
Open MySQL Workbench → open `database/schema.sql` → click ⚡ **Execute**.
(Or run: `mysql -u root -p < database/schema.sql`)

### 4. Add the JDBC driver
Copy the downloaded `mysql-connector-j-x.x.x.jar` into the **`lib/`** folder.
VS Code detects it automatically under *Java Projects → Referenced Libraries*.

### 5. Set your MySQL password
Open `src/util/DBConnection.java` and change:
```java
private static final String PASSWORD = "your_password";
```
> ⚠️ Never push your real password to GitHub.

### 6. Run
**Option A – VS Code:** open `src/Main.java` and click **▶ Run** above `main`.

**Option B – Terminal (Windows PowerShell):**
```powershell
javac -cp "lib/*" -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp "bin;lib/*" Main
```
**Option B – Terminal (Mac/Linux):**
```bash
javac -cp "lib/*" -d bin $(find src -name "*.java")
java -cp "bin:lib/*" Main
```

## 🖥️ Sample Output
```
=====================================
   BUS TICKET RESERVATION SYSTEM
=====================================

1. View all buses
2. Search buses
3. Book ticket
4. View ticket
5. Cancel ticket
6. Add bus (Admin)
7. Exit
Enter choice: 1

ID   Bus Name         From           To          Date        Time      Seats  Fare
1    SRS Travels      Chennai     -> Bangalore   2026-12-20  21:30:00  40     Rs.750.00
2    KPN Travels      Chennai     -> Coimbatore  2026-12-20  22:00:00  36     Rs.900.00
```

## 🔮 Future Improvements
- Password reset / change password
- Seat-number selection (seat map)
- Payment simulation
- Convert to GUI or Spring Boot web app

## 👤 Author
**Your Name** – [GitHub](https://github.com/<your-username>)
