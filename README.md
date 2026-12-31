# Video Game Store — E-Commerce API

## Project Overview

LADIES AND GENTLEMEN, welcome to the finally of the YUU capstone list.

For my third capstone project for the Year Up United Application Development program 

we will be creating a Video Game Store is an e-commerce application that allows users 

to browse video games and gaming accessories, filter products, authenticate their accounts, 

and manage their shopping carts.

For this capstone, I assumed the role of a backend developer responsible for debugging an existing Spring Boot application, implementing new features, and testing API functionality.

## Technologies Used

### Backend

- Java 17
- Spring Boot 4.0.2
- Spring MVC
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- JWT Authentication
- Maven

### Development and Testing Tools

- IntelliJ IDEA
- MySQL Workbench
- Insomnia
- JUnit 5
- Mockito
- Git
- GitHub
- GitHub Projects

## Application Architecture

The application follows a layered architecture to separate responsibilities and maintain an organized codebase.

| Layer | Responsibility |
|---|---|
| Controllers | Handle HTTP requests and responses |
| Services | Handle business logic and validation |
| Repositories | Manage database operations |
| Models | Represent application entities |
| Security | Handle authentication and authorization |

## Features

### User Authentication

The starter application provides authentication through Spring Security and JSON Web Tokens.

- Register new users
- Authenticate existing users
- Generate JWT tokens
- Support USER and ADMIN roles
- Restrict access to protected endpoints

### Phase 1 — Category Management

Implemented the CategoriesController and CategoryService to support category management.

Features include:

- Retrieve all categories
- Retrieve a category by ID
- Retrieve products belonging to a category
- Create categories
- Update categories
- Delete categories
- Restrict category modifications to administrators
- Return appropriate HTTP status codes

Administrator authorization is enforced using:

```java
@PreAuthorize("hasRole('ROLE_ADMIN')")
```

### Phase 2 — Product Bug Fixes

Investigated and resolved two existing bugs in the ProductService class.

#### Bug 1 — Incorrect Product Search Results

**File:** [ProductService.java](src/main/java/org/yearup/service/ProductService.java)

**Affected Method:** `search()`

**Problem**

Some products were missing from search results even though they existed in the database.

**Investigation**

I compared the products returned by the API in Insomnia with the products stored in MySQL.

I then investigated the search method by removing and checking each filter individually to identify which condition was incorrectly excluding products.

**Cause**

The search method contained the following filter:

```java
.filter(Product::isFeatured)
```

This caused the API to return only featured products.

**Solution**

I removed the featured-product filter while preserving the minimum price, maximum price, and subcategory filters.

```java
return products.stream()
               .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
               .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
               .filter(p -> subCategory == null || subCategory.equalsIgnoreCase(p.getSubCategory()))
               .toList();
```

**Result**

Both featured and non-featured products are now included in search results.

**Unit Test:** `searchNotFeatured()` in [ProductServiceTest.java](src/test/java/org/yearup/service/ProductServiceTest.java)

---

#### Bug 2 — Product Stock Not Updating

**File:** [ProductService.java](src/main/java/org/yearup/service/ProductService.java)

**Affected Method:** `update()`

**Problem**

Updating a product returned a successful HTTP response, but changes to its stock quantity were not saved in the database.

**Investigation**

I compared the fields in the Product model with the fields being updated in ProductService.java.

I discovered that the update method was missing the stock setter.

**Cause**

The update method updated the product's name, price, category, description, subcategory, featured status, and image URL, but did not update its stock quantity.

**Solution**

I added the missing stock setter before saving the updated product.

```java
existing.setStock(product.getStock());
```

**Result**

Product updates now include changes to stock quantity.

**Unit Test:** `updateStock()` in [ProductServiceTest.java](src/test/java/org/yearup/service/ProductServiceTest.java)

### Phase 3 — Shopping Cart

Implemented the ShoppingCartController and expanded the ShoppingCartService to allow authenticated users to manage their shopping carts.

Features include:

- Retrieve the current user's shopping cart
- Add products to the cart
- Increase the quantity of existing cart products
- Update product quantities
- Clear the shopping cart
- Retrieve product information for cart items
- Return the updated shopping cart
- Validate product IDs and quantities
- Restrict cart access to authenticated users

Authentication is enforced using:

```java
@PreAuthorize("isAuthenticated()")
```

### Phase 4 — User Profile Management

Planned features:

- Retrieve the authenticated user's profile
- Update personal information
- Update contact information
- Update shipping address
- Restrict profile access to authenticated users

### Phase 5 — Order and Checkout

Planned features:

- Create an order from the user's shopping cart
- Retrieve shipping information
- Create order line items
- Calculate order information
- Clear the shopping cart after checkout
- Prevent checkout when the cart is empty

## Development Progress

| Phase | Description | Status |
|---|---|---|
| Phase 1 | Category Management | Completed |
| Phase 2 | Product Bug Fixes | Completed |
| Phase 3 | Shopping Cart | Completed |
| Phase 4 | User Profile Management | Pending |
| Phase 5 | Order and Checkout | Pending |

## API Endpoints

Base URL:

```text
http://localhost:8080
```

### Authentication

| Method | Endpoint | Access |
|---|---|---|
| POST | `/register` | Public |
| POST | `/login` | Public |

### Categories

| Method | Endpoint | Access |
|---|---|---|
| GET | `/categories` | Public |
| GET | `/categories/{id}` | Public |
| GET | `/categories/{id}/products` | Public |
| POST | `/categories` | ADMIN |
| PUT | `/categories/{id}` | ADMIN |
| DELETE | `/categories/{id}` | ADMIN |

### Products

| Method | Endpoint | Access |
|---|---|---|
| GET | `/products` | Public |
| GET | `/products/{id}` | Public |
| POST | `/products` | ADMIN |
| PUT | `/products/{id}` | ADMIN |
| DELETE | `/products/{id}` | ADMIN |

### Shopping Cart

| Method | Endpoint | Access |
|---|---|---|
| GET | `/cart` | Authenticated |
| POST | `/cart/products/{productId}` | Authenticated |
| PUT | `/cart/products/{productId}` | Authenticated |
| DELETE | `/cart` | Authenticated |

### Product Search Parameters

| Parameter | Data Type | Description |
|---|---|---|
| cat | Integer | Filter by category ID |
| minPrice | BigDecimal | Minimum product price |
| maxPrice | BigDecimal | Maximum product price |
| subCategory | String | Filter by genre or product type |

## Example API Requests

### Retrieve All Products

```http
GET http://localhost:8080/products
```

### Filter by Category

```http
GET http://localhost:8080/products?cat=1
```

### Filter by Price

```http
GET http://localhost:8080/products?minPrice=25&maxPrice=100
```

### Filter by Subcategory

```http
GET http://localhost:8080/products?subCategory=Action
```

### Login

```http
POST http://localhost:8080/login
```

Request body:

```json
{
    "username": "user",
    "password": "password"
}
```

After successfully logging in, the API returns a JWT token that can be used to authenticate protected requests.

### Add Product to Shopping Cart

```http
POST http://localhost:8080/cart/products/1
```

### Update Shopping Cart Quantity

```http
PUT http://localhost:8080/cart/products/1
```

Request body:

```json
{
    "quantity": 3
}
```

### Clear Shopping Cart

```http
DELETE http://localhost:8080/cart
```

## Database

The application uses MySQL for persistent data storage.

Database name:

```text
videogamestore
```

The database schema includes:

- Users
- Profiles
- Categories
- Products
- Shopping cart items
- Orders
- Order line items

The starter database contains three product categories:

1. Console Games
2. PC Games
3. Gaming Accessories

## Installation and Setup

### Prerequisites

- Java 17
- MySQL Server
- MySQL Workbench
- IntelliJ IDEA
- Insomnia

### Step 1 — Clone the Repository

```bash
git clone https://github.com/Taifinkaba/capstone-3.git
```

### Step 2 — Create the Database

Open MySQL Workbench and execute:

```text
database/create_database_videogamestore.sql
```

### Step 3 — Configure the Database Connection

Locate:

```text
src/main/resources/application.properties
```

Configure your local MySQL connection using the following environment variables:

- DB_NAME
- DB_USERNAME
- DB_PASSWORD

### Step 4 — Run the Application

Open the project in IntelliJ IDEA and run the Spring Boot application.

The API will be available at:

```text
http://localhost:8080
```

### Step 5 — Test the API

Open Insomnia and send a GET request to:

```text
http://localhost:8080/products
```

## Demo Accounts

The starter database provides the following accounts for local development and testing.

| Username | Password | Role |
|---|---|---|
| admin | password | ADMIN |
| user | password | USER |
| george | password | USER |

## Testing

### Unit Testing

I implemented unit tests using JUnit 5 and Mockito to verify that the two original product bugs were fixed.

The tests follow the Arrange, Act, and Assert structure, which was taught to us by Dave.

- Arrange: Prepare the necessary objects, data, and expected results.
- Act: Execute the method being tested.
- Assert: Compare the actual result with the expected result.

| Test | Description |
|---|---|
| searchNotFeatured() | Verifies that featured and non-featured products are returned |
| updateStock() | Verifies that changes to product stock are included in the update method |

Test file:

```text
src/test/java/org/yearup/service/ProductServiceTest.java
```

### API Testing

I used Insomnia to manually test application endpoints and run automated response assertions.

Testing included:

- HTTP status codes
- Product search results
- Category management
- Product management
- JWT authentication
- Administrator permissions
- Shopping cart management
- Invalid product IDs
- Invalid quantities
- Unauthorized requests

### Test Results

After completing Phase 3:

| Result | Count |
|---|---|
| Passing assertions | 110 |
| Failing assertions | 32 |
| Total assertions | 142 |

The remaining failures primarily relate to profile management, order creation, and a registration test.

## Interesting Code

One of my favorite parts of this project was implementing the shopping cart service.

The following method retrieves a user's shopping cart records, finds the corresponding products, and constructs a complete ShoppingCart object.

```java
public ShoppingCart getByUserId(int userId)
{
    // load the user's cart rows, look up each product, and build the ShoppingCart - done

    // create new cart, retrieve all cart records
    ShoppingCart cart = new ShoppingCart();
    List<CartItem> cartItemList = this.shoppingCartRepository.findByUserId(userId);

    // check each cart record
    for(CartItem c : cartItemList){
        // get the product detail with the id and create a cart item
        Product p = this.productService.getById(c.getProductId());
        ShoppingCartItem item = new ShoppingCartItem();

        // assign the quantity and add item
        item.setProduct(p);
        item.setQuantity(c.getQuantity());

        cart.add(item);
    }

    // return cart
    return cart;
}
```

I found this method interesting because it combines data from different parts of the application into a single response.

Rather than returning only the individual shopping cart records, the service retrieves the associated product information and builds a complete shopping cart that can be used by the client application.

## Challenges and Solutions

### Debugging an Existing Codebase

One challenge was understanding how the existing application was structured before implementing changes.

Unlike my previous capstone, where I built an application from scratch, this project required me to understand someone else's code.

I worked through the controllers, services, repositories, and models to understand how information traveled through the application before making changes.

### Authentication and Authorization

I learned how to use Spring Security annotations to restrict access to administrator-only and authenticated user endpoints.

This helped me understand the difference between authentication, which verifies a user's identity, and authorization, which determines what actions that user is allowed to perform.

### Shopping Cart Management

Implementing the shopping cart required combining product information with user-specific shopping cart records.

I also needed to determine whether a product already existed in the cart before deciding whether to create a new record or increase the existing quantity.

### Laptop and Hardware Issues

One of my biggest challenges during this capstone was not actually the code, but my laptop.

Throughout the development process, a Lenovo application kept reopening on my screen and taking focus away from whichever application I was using. This made it difficult to write code, run tests, and work without constant interruptions.

On top of that, my mouse pointer would randomly drag itself toward the bottom-left or bottom-right corner of the screen, making it nearly impossible to control.

The only temporary solution I found was to close my laptop, allow it to go to sleep, open it again, and pray that the pointer issue had stopped.

Unfortunately, this would usually give me only 20 to 40 seconds of freedom to write code, assuming the Lenovo application did not decide to interrupt me again.

### Overcoming the Hardware Issues

I spent most of the previous week and the current week working with IT to resolve these issues.

Because the problems occurred during the holiday season and members of the IT department were on vacation, receiving assistance took longer than expected.

Eventually, IT decided to send me a replacement laptop.

Fortunately, I had started working on my capstone early. As my laptop progressively got worse, I was still able to make progress and complete the first three phases of the project.

Although these technical difficulties significantly limited my productivity, starting early allowed me to complete a substantial portion of the capstone despite the circumstances.

This experience reinforced the importance of time management, planning ahead, adaptability, patience, and perseverance when dealing with unexpected challenges.

## Frontend Testing

A pre-existing video game store website was provided as part of the capstone starter files.

I used this website to visually verify the functionality of my backend API.

My development work focused exclusively on the backend.

## Future Improvements

- Complete user profile management
- Implement order creation and checkout
- Expand unit test coverage
- Improve exception handling
- Strengthen input validation
- Improve security configuration
- Complete the remaining Insomnia tests

## What I Learned

Throughout this capstone, I developed a better understanding of:

- Debugging existing applications
- Reading and understanding existing codebases
- RESTful API development
- Spring Boot
- Layered application architecture
- Dependency injection
- CRUD operations
- JPA repositories
- MySQL database management
- JWT authentication
- Role-based authorization
- HTTP status codes
- Unit testing with JUnit and Mockito
- API testing with Insomnia
- Problem-solving and adaptability
- Time management when facing unexpected challenges

## Acknowledgments

I would like to thank Dave for teaching us the concepts and development practices that helped me complete this project, including the Arrange, Act, and Assert approach to unit testing.

I would also like to thank Year Up United and the IT department for their support throughout the program and for assisting me with my laptop issues.

## Author

**Taifinkaba Chowdhury**

Year Up United — Application Development

[GitHub Profile](https://github.com/Taifinkaba)
