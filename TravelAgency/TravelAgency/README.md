# Travel Agency Management System

A very simple beginner-level web project.

| Layer | Technology |
|---|---|
| Frontend | HTML + CSS |
| Backend | Core Java (uses the web server built into the JDK, no Tomcat, no frameworks) |
| Database connectivity | JDBC |
| Database | MySQL |

## Features

1. **View Travel Packages** - shows all packages from the database
2. **Customer Registration** - saves a new customer and gives a Customer ID
3. **Book a Travel Package** - saves a booking for a customer

---

## Project Structure

```
TravelAgency/
├── README.md                  <- this file
├── compile.bat / compile.sh   <- compiles the Java code (Windows / Linux-Mac)
├── run.bat / run.sh           <- starts the project (Windows / Linux-Mac)
├── .gitignore
├── database/
│   └── travel_agency.sql      <- creates the database, 3 tables and sample packages
├── lib/
│   └── README.txt             <- put the MySQL Connector jar here
├── src/                       <- all Java source code
│   ├── Main.java              <- starts the web server
│   ├── DBConnection.java      <- connects Java to MySQL (JDBC)
│   ├── Customer.java          <- model: one customer
│   ├── TravelPackage.java     <- model: one package
│   ├── CustomerDAO.java       <- SQL for customers (INSERT, SELECT)
│   ├── PackageDAO.java        <- SQL for packages (SELECT)
│   ├── BookingDAO.java        <- SQL for bookings (INSERT)
│   ├── WebHelper.java         <- helper methods (send page, read form, page layout)
│   ├── StaticFileHandler.java <- serves index.html, register.html, style.css
│   ├── PackagesHandler.java   <- Feature 1 page
│   ├── RegisterHandler.java   <- Feature 2 logic
│   └── BookHandler.java       <- Feature 3 form and logic
├── web/                       <- frontend files
│   ├── index.html             <- home page
│   ├── register.html          <- registration form
│   └── style.css              <- styling for all pages
└── docs/
    └── CODE_EXPLANATION.md    <- file-by-file explanation + interview questions
```

---

## Installation and Running (Step by Step)

### Step 1: Install the software

1. **JDK 11 or newer** - check with `java -version` and `javac -version` in a terminal.
   Download from https://adoptium.net if missing.
2. **MySQL Server** (and MySQL Workbench or the `mysql` command line).
   Remember the **root password** you set during installation.

### Step 2: Create the database

**Option A - MySQL Workbench:** open `database/travel_agency.sql` (File > Open SQL Script), then click the lightning-bolt **Run** button.

**Option B - Command line** (run from the project folder):

```
mysql -u root -p < database/travel_agency.sql
```

Verify:

```sql
USE travel_agency;
SHOW TABLES;                 -- should list bookings, customers, packages
SELECT * FROM packages;      -- should show 6 packages
```

> Run the script only **once**. Running it again would add the 6 sample packages a second time.
> To start fresh: `DROP DATABASE travel_agency;` and run the script again.

### Step 3: Download the MySQL Connector jar

1. Download MySQL Connector/J (Platform Independent ZIP) from https://dev.mysql.com/downloads/connector/j/
2. Copy the `mysql-connector-j-x.x.x.jar` file into the **`lib`** folder of this project.

### Step 4: Set your MySQL password

Open `src/DBConnection.java` and change the two lines to match your MySQL login:

```java
private static final String USER = "root";
private static final String PASSWORD = "root";   // <- put YOUR password here
```

### Step 5: Compile

- Windows: double-click `compile.bat` (or run it in Command Prompt)
- Linux / Mac: `chmod +x compile.sh run.sh` once, then `./compile.sh`

You should see: `Compilation successful.`

### Step 6: Run

- Windows: `run.bat`
- Linux / Mac: `./run.sh`

Expected output:

```
Database connection: OK
Server started. Open http://localhost:8080 in your browser.
```

Open **http://localhost:8080** in your browser. Press `Ctrl + C` in the terminal to stop.

> Always run the scripts from inside the project folder, because the server reads the `web` folder using a relative path.

---

## How to Test

| # | Test | Expected result |
|---|---|---|
| 1 | Open http://localhost:8080 | Home page with 3 cards |
| 2 | Click **View Packages** | Table with 6 packages |
| 3 | Click **Register**, fill the form, submit | "Registration Successful" and a Customer ID (e.g. 1) |
| 4 | Register again with the **same email** | Error: email already registered |
| 5 | Click **Book Now** on a package, enter the Customer ID, pick a future date, persons = 2 | "Booking Confirmed" with total = price x 2 |
| 6 | Book with a Customer ID that does not exist (e.g. 999) | Error: customer not found |
| 7 | Check the database | See below |

Check the saved data in MySQL:

```sql
USE travel_agency;
SELECT * FROM customers;
SELECT * FROM bookings;

-- Bonus: see booking with names (a JOIN query)
SELECT b.booking_id, c.name, p.package_name, b.travel_date, b.num_persons, b.total_price
FROM bookings b
JOIN customers c ON b.customer_id = c.customer_id
JOIN packages  p ON b.package_id  = p.package_id;
```

---

## Troubleshooting

| Problem | Solution |
|---|---|
| `Database connection: FAILED -> Access denied for user 'root'` | Wrong password in `DBConnection.java`. |
| `Database connection: FAILED -> Unknown database 'travel_agency'` | You have not run `database/travel_agency.sql` yet (Step 2). |
| `MySQL driver not found` | The connector jar is missing from the `lib` folder (Step 3). |
| `Communications link failure` | MySQL server is not running. Start the MySQL service. |
| `Address already in use` | Port 8080 is busy. Change `int port = 8080;` in `Main.java`, then compile again. |
| Page shows "Page not found" for `/` | You started the program from the wrong folder. `cd` into `TravelAgency` first. |
| `javac is not recognized` | JDK is not installed or not on the PATH (Step 1). |

---

## How the project works (short version)

```
Browser  --request-->  Handler class (Java)  --calls-->  DAO class  --JDBC-->  MySQL
Browser  <--HTML page--  Handler class (Java)  <--data--  DAO class  <--rows--  MySQL
```

Read `docs/CODE_EXPLANATION.md` for the full explanation of every file.
