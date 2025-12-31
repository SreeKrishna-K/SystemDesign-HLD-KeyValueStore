# KeyValueStore - Sharded Key-Value Store

A distributed key-value store built with Spring Boot and MySQL that demonstrates database sharding using JDBC.

## Architecture

- **Sharding Strategy**: Keys are distributed across two MySQL shards based on their first character (a-m → shard1, n-z → shard2)
- **Data Access**: Pure JDBC with HikariCP connection pooling (no JPA)
- **API**: REST endpoints for CRUD operations
- **TTL Support**: Automatic expiration of keys based on time-to-live

## Features

- ✅ Database sharding across 2 MySQL instances
- ✅ Automatic shard routing based on key ranges
- ✅ TTL-based expiration
- ✅ REST API (GET, POST, DELETE)
- ✅ Connection pooling with HikariCP
- ✅ UPSERT operations for efficient writes

## Quick Start

### Prerequisites

- Java 21+
- Maven 3.6+
- MySQL 8.0+
- Two MySQL databases: `shard1` and `shard2`

### Database Setup

Run the setup script in both databases:

```bash
mysql -u root -p shard1 < src/main/resources/setup-shards.sql
mysql -u root -p shard2 < src/main/resources/setup-shards.sql
```

### Configuration

Edit `src/main/resources/application.properties`:

```properties
# Shard 1 Configuration (keys a-m)
app.datasource.shard1.jdbc-url=jdbc:mysql://localhost:3306/shard1
app.datasource.shard1.username=root
app.datasource.shard1.password=password

# Shard 2 Configuration (keys n-z)
app.datasource.shard2.jdbc-url=jdbc:mysql://localhost:3306/shard2
app.datasource.shard2.username=root
app.datasource.shard2.password=password
```

### Run

```bash
mvn spring-boot:run
```

## API Endpoints

### Get a value
```http
GET /?key=mykey
```

### Put a value
```http
POST /
Content-Type: application/json

{
  "key": "mykey",
  "valueString": "myvalue",
  "ttl": 3600000
}
```

### Delete a value
```http
DELETE /?key=mykey
```

## Shard Routing

Keys are automatically routed to shards based on their first character:

- **Shard 1**: Keys starting with a-m (case-insensitive)
- **Shard 2**: Keys starting with n-z (case-insensitive)
- **Default**: Non-alphabetic keys go to Shard 1

## Implementation Details

- **ShardedStoreService**: Core service handling shard routing and database operations
- **ShardRoutingService**: Determines which shard a key belongs to
- **DataSourceConfig**: Configures two separate HikariCP datasources
- **StoreController**: REST API endpoints

## Technology Stack

- Spring Boot 4.0.1
- MySQL 8.0
- HikariCP
- Lombok
- Maven

## Design Patterns

- **Sharding Pattern**: Horizontal partitioning of data
- **Repository Pattern**: Clean separation of data access
- **Service Layer**: Business logic abstraction
- **DTO Pattern**: Data transfer for API layer
