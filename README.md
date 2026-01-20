# Ecommerce Backend API

A minimal e-commerce backend API built with Spring Boot and MongoDB.

## Features

- Product management (create, list products)
- Shopping cart operations (add items, view cart, clear cart)
- Order creation from cart with stock validation
- Payment processing with webhook support
- MongoDB database integration

## Technologies

- Java 17
- Spring Boot 3.2.1
- MongoDB
- Maven
- Lombok

## Prerequisites

- Java 17 or higher
- Maven
- MongoDB running on localhost:27017

## Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Products
- `POST /api/products` - Create a new product
- `GET /api/products` - Get all products

### Cart
- `POST /api/cart/add` - Add item to cart
- `GET /api/cart/{userId}` - View user's cart
- `DELETE /api/cart/{userId}/clear` - Clear user's cart

### Orders
- `POST /api/orders` - Create order from cart
- `GET /api/orders/{orderId}` - Get order details

### Payments
- `POST /api/payments/create` - Initiate payment
- `POST /api/webhooks/payment` - Payment webhook callback

## Database

MongoDB database: `ecommerce_db`

Collections:
- users
- products
- cart_items
- orders
- order_items
- payments
