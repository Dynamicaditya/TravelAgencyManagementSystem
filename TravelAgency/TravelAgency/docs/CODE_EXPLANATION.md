# Code Explanation (for learning and interviews)

## 1. The big picture

Think of a restaurant:

| Restaurant | Our project |
|---|---|
| Menu card the customer sees | HTML + CSS (`web` folder) |
| Waiter who takes the order | Handler classes (`PackagesHandler`, `RegisterHandler`, `BookHandler`) |
| Chef who gets the ingredients | DAO classes (`CustomerDAO`, `PackageDAO`, `BookingDAO`) |
| Pipe to the storeroom | JDBC (`DBConnection`) |
| Storeroom | MySQL database `travel_agency` |

**Request flow (example: registration)**

1. User fills `register.html` and clicks Register.
2. The browser sends the data to `/register-customer` (HTTP POST).
3. `Main` has connected that address to `RegisterHandler`, so its `handle()` method runs.
4. `RegisterHandler` reads the form data, checks it, and builds a `Customer` object.
5. It calls `CustomerDAO.addCustomer()`, which runs an SQL `INSERT` through JDBC.
6. MySQL saves the row and gives back the new `customer_id`.
7. The handler builds a success page and sends it to the browser.

---

## 2. Database (`database/travel_agency.sql`)

Three tables:

**customers** - `customer_id` (primary key, auto number), `name`, `email` (UNIQUE), `phone`, `city`

**packages** - `package_id` (primary key), `package_name`, `destination`, `duration_days`, `price`, `description`

**bookings** - `booking_id` (primary key), `customer_id` (foreign key), `package_id` (foreign key), `travel_date`, `num_persons`, `total_price`, `booking_date`

Key words:
- **PRIMARY KEY** - uniquely identifies each row.
- **AUTO_INCREMENT** - MySQL gives 1, 2, 3... automatically.
- **UNIQUE** - two rows cannot have the same value (so one email cannot register twice).
- **FOREIGN KEY** - links `bookings` to `customers` and `packages`. You cannot book for a customer or package that does not exist.
- **DECIMAL(10,2)** - number with 2 decimal places, good for money.

---

## 3. Java files, one by one

### `DBConnection.java` - connects Java to MySQL
- `URL` = `jdbc:mysql://localhost:3306/travel_agency` -> "use the MySQL driver, on this computer, port 3306, database travel_agency".
- `Class.forName("com.mysql.cj.jdbc.Driver")` loads the driver from the jar in `lib`.
- `DriverManager.getConnection(URL, USER, PASSWORD)` opens the connection and returns a `Connection` object.

### `Customer.java` and `TravelPackage.java` - model classes
Plain classes with private fields, a constructor and getters. They carry data from one place to another (like a box holding one row).

### `CustomerDAO.java`, `PackageDAO.java`, `BookingDAO.java` - DAO classes
**DAO = Data Access Object.** All SQL lives here so the rest of the code never writes SQL.

Basic JDBC steps used everywhere:

1. `Connection con = DBConnection.getConnection();`
2. `PreparedStatement ps = con.prepareStatement(sql);` (SQL with `?` placeholders)
3. `ps.setString(1, value);` fill the placeholders
4. **INSERT:** `ps.executeUpdate();`  **SELECT:** `ResultSet rs = ps.executeQuery();`
5. For SELECT, loop with `while (rs.next())` and read columns using `rs.getInt("package_id")`, `rs.getString("package_name")` etc.
6. Close everything. We use `try (...)` (try-with-resources) which closes automatically.

Why `PreparedStatement` (the `?` marks)? It prevents **SQL injection**, an attack where a user types SQL code in a form field.

| Method | SQL | Operation |
|---|---|---|
| `CustomerDAO.addCustomer` | `INSERT INTO customers ...` | INSERT |
| `CustomerDAO.customerExists` | `SELECT ... WHERE customer_id = ?` | SELECT |
| `PackageDAO.getAllPackages` | `SELECT * FROM packages` | SELECT |
| `PackageDAO.getPackageById` | `SELECT * FROM packages WHERE package_id = ?` | SELECT |
| `BookingDAO.addBooking` | `INSERT INTO bookings ...` | INSERT |

### `Main.java` - starting point
- Tests the database connection and prints OK or FAILED.
- Creates a web server with `HttpServer.create(...)` on port 8080. This class is built into the JDK, so no Tomcat is needed.
- `createContext("/packages", new PackagesHandler())` means: "when the browser asks for `/packages`, let `PackagesHandler` answer".

### `StaticFileHandler.java`
Sends the ready-made files in `web/` (`index.html`, `register.html`, `style.css`) exactly as they are. Opening `/` shows `index.html`. It also returns a 404 "Page not found" page for unknown addresses.

### `WebHelper.java`
Small helper methods:
- `sendHtml` - sends a page to the browser.
- `readForm` / `parseQuery` - converts form data like `name=Ravi&city=Puri` into a `Map`.
- `escape` - converts `<` `>` `&` `"` to safe text, preventing **XSS** (HTML/JavaScript injection).
- `page` - the common menu bar + footer layout so we do not repeat it.

### `PackagesHandler.java` - Feature 1
Calls `getAllPackages()`, loops over the list and builds an HTML table row for each package, with a "Book Now" link.

### `RegisterHandler.java` - Feature 2
Reads name/email/phone/city, validates, creates a `Customer`, calls `addCustomer()`, shows the new Customer ID. If MySQL error code **1062** (duplicate entry) happens, it shows "email already registered".

### `BookHandler.java` - Feature 3
- **GET /book:** loads packages and builds the drop-down list.
- **POST /book:** converts text to numbers, validates (persons >= 1, date not in the past), checks the customer exists, loads the package, calculates `total = price x persons`, calls `addBooking()`, shows the confirmation.

---

## 4. Frontend files

- `index.html` - home page with the menu bar and 3 cards.
- `register.html` - the form. Important attributes: `action="/register-customer"` (where to send the data) and `method="post"` (how to send it). Each input has a `name` which Java uses to read the value.
- `style.css` - colors, menu bar, table, form and button styles, shared by all pages.

---

## 5. Concepts used (all beginner level)

Classes and objects, constructors, getters, `String`, `int`, `double`, `List` / `ArrayList`, `Map` / `HashMap`, `if/else`, `for` and `while` loops, `try/catch` exception handling, interface (`HttpHandler`), JDBC basics.

---

## 6. Likely interview questions and short answers

**Q1. What is JDBC?**
Java Database Connectivity - a Java API that lets a Java program connect to a database, send SQL and read results.

**Q2. What are the steps to connect Java with MySQL?**
Add the MySQL connector jar -> load the driver -> `DriverManager.getConnection(url, user, password)` -> create a `PreparedStatement` -> execute -> read `ResultSet` -> close the connection.

**Q3. Difference between `executeQuery()` and `executeUpdate()`?**
`executeQuery()` is for SELECT and returns a `ResultSet`. `executeUpdate()` is for INSERT/UPDATE/DELETE and returns the number of rows affected.

**Q4. Why `PreparedStatement` instead of `Statement`?**
It is safer (prevents SQL injection) and faster when run repeatedly.

**Q5. What is a DAO?**
Data Access Object - a class that contains all database code for one table, keeping SQL separate from the rest of the program.

**Q6. What is a primary key and a foreign key?**
A primary key uniquely identifies a row. A foreign key in one table refers to the primary key of another table (`bookings.customer_id` -> `customers.customer_id`).

**Q7. Why did you not use Spring Boot or Tomcat?**
To keep the project simple and show the core concepts myself: HTTP request handling, JDBC and SQL. The JDK has a built-in `HttpServer` that is enough for this.

**Q8. What is the difference between GET and POST?**
GET asks for data and puts values in the URL. POST sends form data in the request body (used for registration and booking).

**Q9. How do you stop SQL injection and XSS?**
SQL injection: `PreparedStatement` with `?`. XSS: the `escape()` method before showing user text in HTML.

**Q10. How is the total price calculated?**
`price per person x number of persons`, calculated in `BookHandler` using the price read from the database, not from the browser (so the user cannot change the price).

**Q11. What does try-with-resources do?**
`try (Connection con = ...)` closes the connection automatically when the block ends, even if an error occurs.

**Q12. Possible improvements?** (be ready to say these, do not build them)
Login with password hashing, view "my bookings", cancel booking, admin panel to add packages, connection pooling, using a framework like Spring Boot for larger projects.
