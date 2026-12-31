# EasyShop — E-Commerce REST API

## Project Overview

EasyShop is a Java-based e-commerce application developed as my final individual capstone for the Year Up United Software Development program.

The application provides a RESTful API that allows customers to browse products, filter search results, manage shopping carts and update their profiles. Administrators can manage product categories, product information and inventory.

This project builds upon the provided EasyShop starter application and demonstrates my ability to understand an existing codebase, identify and resolve bugs, implement new features, test API endpoints and develop maintainable software.

---

## Features

### Customer Features

- User registration and login.
- JWT-based authentication.
- Browse available products.
- View products by category.
- Filter products by price and subcategory.
- Add products to a shopping cart.
- Update product quantities.
- View shopping cart contents.
- Clear the shopping cart.
- View and update personal profiles.

### Administrator Features

- Create, retrieve, update and delete categories.
- Create, retrieve, update and delete products.
- Manage product inventory.
- Update product prices and descriptions.
- Restrict administrative operations to authorized users.

### Bonus Feature

- Convert a shopping cart into an order through the checkout API, if the optional checkout implementation has been completed.

---

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming |
| Spring Boot | Application development |
| Spring MVC | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| MySQL | Relational database |
| HTML | Frontend structure |
| CSS | Frontend styling |
| JavaScript | Frontend functionality |
| Maven | Dependency management |
| JUnit | Unit testing |
| Mockito | Mocking dependencies |
| Insomnia | API testing |
| IntelliJ IDEA | Development environment |
| Git and GitHub | Version control |

---

## Application Architecture

EasyShop follows a layered architecture that separates responsibilities and improves code readability, maintainability and organization.

```mermaid
flowchart TD
    A[EasyShop Frontend / Insomnia] --> B[Controller Layer]
    B --> C[Service Layer]
    C --> D[Repository Layer]
    D --> E[(MySQL Database)]
    F[Spring Security and JWT] --> B
```

### Controller Layer

Handles incoming HTTP requests and returns appropriate responses to the client.

### Service Layer

Contains business logic, validation and reusable methods.

### Repository Layer

Handles communication between the application and the database using Spring Data JPA.

### Model Layer

Represents application data such as products, categories, users, profiles, shopping carts and orders.

### Security Layer

Handles authentication, authorization, JWT tokens and access to protected endpoints.

---

## Project Structure

```text
capstone-api-starter/
│
├── database/
│   └── create_database_easyshop.sql
│
├── src/
│   ├── main/
│   │   ├── java/org/yearup/
│   │   │   ├── controllers/
│   │   │   ├── models/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── ECommerceApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

### Frontend Structure

```text
capstone-client-easyshop/
│
├── css/
├── images/
├── js/
│   └── services/
├── templates/
└── index.html
```

The frontend is provided separately as part of the capstone starter files.

---

## Database Design

The application uses a MySQL database named `easyshop`.

| Table | Description |
|---|---|
| users | Stores user accounts and roles |
| profiles | Stores customer contact and address information |
| categories | Stores product categories |
| products | Stores product details, prices and inventory |
| shopping_cart | Stores customer cart items and quantities |
| orders | Stores customer orders |
| order_line_items | Stores individual products within orders |

### Database Relationships

```mermaid
erDiagram
    USERS ||--|| PROFILES : has
    USERS ||--o{ SHOPPING_CART : owns
    CATEGORIES ||--o{ PRODUCTS : contains
    PRODUCTS ||--o{ SHOPPING_CART : appears_in
    USERS ||--o{ ORDERS : places
    ORDERS ||--o{ ORDER_LINE_ITEMS : contains
    PRODUCTS ||--o{ ORDER_LINE_ITEMS : purchased_as
```

---

## API Endpoints

The application runs on:

```text
http://localhost:8080
```

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | /register | Register a new user |
| POST | /login | Authenticate a user |

### Categories

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | /categories | Retrieve all categories | Public |
| GET | /categories/{id} | Retrieve category by ID | Public |
| GET | /categories/{id}/products | Retrieve products by category | Public |
| POST | /categories | Create a new category | Admin |
| PUT | /categories/{id} | Update a category | Admin |
| DELETE | /categories/{id} | Delete a category | Admin |

### Products

| Method | Endpoint | Description | Access |
|---|---|---|---|
| GET | /products | Retrieve all products | Public |
| GET | /products/{id} | Retrieve a product by ID | Public |
| POST | /products | Create a product | Admin |
| PUT | /products/{id} | Update a product | Admin |
| DELETE | /products/{id} | Delete a product | Admin |

### Product Filtering

Products can be filtered using optional query parameters.

| Parameter | Description |
|---|---|
| cat | Category ID |
| minPrice | Minimum product price |
| maxPrice | Maximum product price |
| subCategory | Product subcategory, such as color |

Example:

```http
GET /products?cat=1&minPrice=25&maxPrice=100
```

### Shopping Cart

| Method | Endpoint | Description |
|---|---|---|
| GET | /cart | Retrieve the current user's shopping cart |
| POST | /cart/products/{productId} | Add a product to the cart |
| PUT | /cart/products/{productId} | Update product quantity |
| DELETE | /cart | Clear the shopping cart |

All shopping cart operations require authentication.

### User Profile

| Method | Endpoint | Description |
|---|---|---|
| GET | /profile | Retrieve the current user's profile |
| PUT | /profile | Update the current user's profile |


---

## Bugs Identified and Fixed

### Bug 1: Product Search

The original product search logic excluded non-featured products even when no featured-product filter was requested.

The issue was resolved by correcting the filtering logic to ensure that products are returned according to the requested search parameters.

### Bug 2: Product Stock Update

The product update operation did not correctly update the available stock quantity in the database.

The issue was resolved by including the stock quantity when updating the existing product.

```java
//existing.setStock(product.getStock());

//return productRepository.save(existing);
```

This ensures inventory changes are saved correctly.

---

## Interesting Piece of Code

One of the most interesting implementations in this project is the reusable shopping cart quantity validation method.

```java
private ShoppingCart saveQuantity(CartItem row,
                                  int quantity,
                                  Product product)
{
    // Validate the requested quantity
    if (quantity < 1) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Quantity must be positive");
    }

    // Check available inventory
    if (quantity > product.getStock()) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Not enough stock");
    }

    // Update and save the quantity
    row.setQuantity(quantity);
    shoppingCartRepository.save(row);

    // Return the updated shopping cart
    return getByUserId(row.getUserId());
}
```

This method is shared between the add-product and update-quantity operations.

Instead of repeating the same validation logic in multiple methods, the application uses one reusable method.

This demonstrates the **DRY (Don't Repeat Yourself) principle**, improves maintainability and ensures consistent validation across shopping cart operations.

---

## Authentication and Security

EasyShop uses Spring Security and JSON Web Tokens (JWT) to protect restricted API endpoints.

### User Roles

**USER**

- Browse products and categories.
- Manage personal shopping carts.
- View and update personal profiles.

**ADMIN**

- Create, update and delete products.
- Create, update and delete categories.
- Manage inventory.

Protected operations use the authenticated user's identity rather than accepting an arbitrary user ID from the client.

Passwords are stored using password hashing rather than plain text.

---

## Getting Started

### Prerequisites

Before running the application, ensure the following are installed:

- Java Development Kit (JDK) 17
- IntelliJ IDEA
- MySQL Server
- MySQL Workbench
- Maven or the supplied Maven Wrapper
- Insomnia
- Python 3 for serving the frontend locally

### Step 1: Open the Project

Open the `capstone-api-starter` folder in IntelliJ IDEA and allow Maven to download the required dependencies.

### Step 2: Set Up the Database

1. Open MySQL Workbench.
2. Connect to your local MySQL server.
3. Open the following SQL file:

```text
database/create_database_easyshop.sql
```

4. Execute the SQL script.

**Warning:** The supplied script drops and recreates the EasyShop database. Back up any existing data before executing it.

### Step 3: Configure the Database Connection

Open:

```text
src/main/resources/application.properties
```

Configure the datasource properties using your local database credentials.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/easyshop
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

Set the required environment variables in your local environment or IntelliJ run configuration.

Do not upload real database passwords or JWT signing secrets to GitHub.

### Step 4: Run the Backend

Locate and run:

```java
ECommerceApplication.java
```

Alternatively, run the following command in PowerShell from the API project folder:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend should become available at:

```text
http://localhost:8080
```

### Step 5: Run the Frontend

Navigate to the frontend directory:

```text
capstone-web-applications/capstone-client-easyshop
```

Open a terminal in this directory and run:

```powershell
python -m http.server 5500
```

Open the following URL in a browser:

```text
http://localhost:5500
```

Keep the Spring Boot backend running while using the frontend.

### Step 6: Register a User

Since the supplied frontend does not include a registration form, register a customer using Insomnia.

```http
POST http://localhost:8080/register
```

JSON request body:

```json
{
    "username": "customer1",
    "password": "LocalDemoPassword123!",
    "confirmPassword": "LocalDemoPassword123!",
    "role": "USER"
}
```

Use a unique username.

### Step 7: Log In

```http
POST http://localhost:8080/login
```

JSON request body:

```json
{
    "username": "customer1",
    "password": "LocalDemoPassword123!"
}
```

Copy the returned JWT token and use Bearer Token authentication when testing protected endpoints in Insomnia.

Customers can also use their registered credentials to log in through the frontend.

---

## Testing

The application uses automated unit testing and manual API testing to validate application functionality.

### Automated Testing

JUnit and Mockito were used to test product service functionality.

| Test Case | Result |
|---|---|
| Unfiltered search includes non-featured products | Passed |
| Product stock updates are saved correctly | Passed |

```text
Tests run: 2
Passed: 2
Failed: 0
```

Tests can be executed directly through IntelliJ IDEA or using:

```powershell
.\mvnw.cmd test
```

### Manual API Testing

Insomnia is used to validate API endpoints, authentication, request bodies and HTTP response codes.

| Test Scenario | Expected Result |
|---|---|
| Retrieve all categories | 200 OK |
| Retrieve all products | 200 OK |
| Register a new customer | 201 Created |
| Log in with valid credentials | 200 OK |
| Access cart without authentication | 401 Unauthorized |
| Perform admin operations without permission | 403 Forbidden |
| Request a nonexistent product | 404 Not Found |
| Add a product to the shopping cart | Product added |
| Add an existing cart product | Quantity increases |
| Update product quantity | Quantity updated |
| Enter an invalid quantity | Request rejected |
| Clear the shopping cart | Empty cart returned |
| Update user profile | Profile changes saved |

The manual testing table documents expected behavior to verify during API testing.

---

## Java and Software Development Concepts Demonstrated

This project applies concepts learned throughout the Java Software Development program, including:

- Variables and data types
- Conditional statements
- Loops
- Methods
- Classes and objects
- Constructors
- Encapsulation
- Interfaces
- Collections
- Lambda expressions
- Java Stream API
- Exception handling
- Dependency injection
- Object-oriented programming
- Layered software architecture
- CRUD operations
- RESTful API development
- HTTP methods and status codes
- JSON data handling
- Relational databases
- SQL queries
- Spring Data JPA
- Input validation
- Authentication and authorization
- Unit testing
- Debugging
- Git and GitHub version control
- DRY programming principles

---

## Development Timeline

| Day | Development Focus |
|---|---|
| Day 1 | Project setup, database configuration and category endpoints |
| Day 2 | Product bug fixes, product management and API testing |
| Day 3 | Shopping cart functionality, authentication and profile management |
| Day 4 | Additional features, unit testing, documentation and final project demonstration |

The project follows an incremental development approach, with Git commits documenting individual features, bug fixes, tests and improvements.

---

## Application Screenshots

<!--
Add your actual project screenshots here.

Suggested examples:

![EasyShop Homepage](docs/screenshots/homepage.png)

![Product Filtering](docs/screenshots/products.png)

![Shopping Cart](docs/screenshots/cart.png)

![User Profile](docs/screenshots/profile.png)

![Insomnia API Testing](docs/screenshots/api-testing.png)

![Unit Test Results](docs/screenshots/unit-tests.png)
-->

---

## Challenges and Lessons Learned

Throughout the development of EasyShop, I encountered several challenges, including database connectivity issues, incorrect endpoint mappings, authentication errors and unsuccessful unit tests.

Resolving these issues helped me improve my understanding of:

- Reading and interpreting application error messages.
- Debugging Spring Boot applications.
- Connecting Java applications to MySQL.
- Understanding HTTP response codes.
- Implementing controller and service communication.
- Testing protected API endpoints.
- Writing reusable and maintainable code.
- Managing project development through Git commits.

These challenges strengthened my problem-solving skills and confidence in backend software development.

---

## Future Improvements

- Add a customer registration form to the frontend.
- Add individual shopping cart item removal.
- Add quantity adjustment controls to the frontend.
- Develop a complete checkout interface.
- Implement customer order history.
- Add payment gateway integration.
- Develop an administrator dashboard.
- Expand automated test coverage.
- Deploy the application to a cloud hosting platform.
- Improve frontend responsiveness and accessibility.

---

## Conclusion

EasyShop represents the culmination of my Java Software Development training.

This project combines Java programming, object-oriented programming, Spring Boot, REST APIs, database management, security, debugging and automated testing into a practical e-commerce application.

Through this capstone, I strengthened my technical skills and demonstrated my ability to work with an existing codebase, resolve technical challenges and implement functional backend features while following clean coding practices.

---

## Acknowledgments

This project was developed as an individual Java capstone for the Year Up United Software Development program.

The supplied EasyShop frontend, database scripts and starter API provided the foundation for the project. My contributions focused on backend feature implementation, bug fixes, application logic, testing and documentation.