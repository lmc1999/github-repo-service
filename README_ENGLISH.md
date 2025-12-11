# GitHub Repository Service

A RESTful API service based on Spring Boot for fetching and caching GitHub repository information.

## Project Overview

This project retrieves detailed information about specified repositories by calling the GitHub API and caches the results in a MySQL database to improve subsequent query performance and reduce the frequency of GitHub API calls.

## Key Features

- 🔍 **Fetch GitHub Repository Information**: Retrieve detailed information by repository owner and repository name
- 💾 **Database Caching**: Cache repository information in MySQL to avoid redundant GitHub API calls
- 📝 **API Documentation**: Integrated Swagger UI for interactive API documentation
- 🔄 **Database Migration**: Use Flyway to manage database versions
- ✅ **Complete Testing**: Includes E2E test cases

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA** - Data persistence
- **MySQL** - Database
- **Flyway** - Database migration tool
- **Lombok** - Code simplification
- **SpringDoc OpenAPI 3** - API documentation (Swagger)
- **RestTemplate** - HTTP client
- **REST Assured** - API testing

## Project Structure

```
github-repo-service/
├── src/
│   ├── main/
│   │   ├── java/com/github/repo/
│   │   │   ├── config/              # Configuration classes
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── exception/           # Exception handling
│   │   │   ├── model/               # Entity classes
│   │   │   ├── repository/          # Data access layer
│   │   │   ├── service/             # Business logic layer
│   │   │   └── GithubRepoServiceApplication.java
│   │   └── resources/
│   │       ├── application.yml      # Configuration file
│   │       └── db/migration/        # Flyway migration scripts
│   └── test/                        # Test code
├── database/
│   └── init.sql                     # Database initialization script
└── pom.xml
```

## Quick Start

### Prerequisites

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### Installation Steps

1. **Clone the Project**
```bash
git clone <your-repo-url>
cd github-repo-service
```

2. **Create Database**
```sql
CREATE DATABASE github_repo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**Option 1: Using Flyway (Recommended)**
- The database tables will be created automatically when you start the application

**Option 2: Manual Initialization**
```bash
mysql -u root -p < database/init.sql
```

3. **Configure Database Connection**

Edit `src/main/resources/application.yml` and modify the database connection information:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/github_repo_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: your_password
```

4. **Run the Application**
```bash
mvn spring-boot:run
```

The application will start at `http://localhost:8080`

## API Usage

### Get Repository Information

**Request**
```http
GET /repositories/{owner}/{repository-name}
```

**Parameters**
- `owner`: GitHub repository owner username
- `repository-name`: Repository name

**Example**
```bash
curl http://localhost:8080/repositories/octocat/Hello-World
```

**Response**
```json
{
  "fullName": "octocat/Hello-World",
  "description": "My first repository on GitHub!",
  "cloneUrl": "https://github.com/octocat/Hello-World.git",
  "stars": 3343,
  "createdAt": "2011-01-26T19:01:12"
}
```

### Swagger API Documentation

After starting the application, visit the following URLs to view the interactive API documentation:

- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs (JSON): http://localhost:8080/api-docs

## Database Design

### repository Table

| Field | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key, auto-increment |
| owner | VARCHAR | Repository owner |
| repo_name | VARCHAR | Repository name |
| full_name | VARCHAR | Full name (owner/repo_name) |
| description | TEXT | Repository description |
| clone_url | VARCHAR | Git clone URL |
| stars | INT | Star count |
| created_at | DATETIME | Repository creation time (UTC) |
| cached_at | DATETIME | Cache time |

**Indexes:**
- Unique index on `(owner, repo_name)` - Prevents duplicate caching
- Index on `owner` - Optimizes queries by owner
- Index on `cached_at` - Supports cache expiration queries

## Running Tests

```bash
# Run all tests
mvn test

# Run E2E tests
mvn test -Dtest=RepositoryControllerE2ETest
```

**Note**: Before running E2E tests, update the test parameters in `RepositoryControllerE2ETest.java` with your actual GitHub username and repository name.

## Configuration

Main configuration items (`application.yml`):

```yaml
# Server port
server:
  port: 8080

# GitHub API URL
github:
  api:
    url: https://api.github.com/repos

# Database configuration
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/github_repo_db
    username: root
    password: 123456
  
  # Flyway configuration
  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration
```

## Workflow

1. Client requests information for a specified repository
2. Service first queries the database cache
3. If cache exists, return cached data directly
4. If cache does not exist:
   - Call GitHub API to fetch latest data
   - Save to database
   - Return to client

## Error Handling

| HTTP Status Code | Description |
|-----------------|-------------|
| 200 | Successfully retrieved repository information |
| 404 | Repository not found |
| 500 | Internal server error |

## API Response Fields

- `fullName`: Repository full name in format `owner/repository-name`
- `description`: Repository description
- `cloneUrl`: Git clone URL for the repository
- `stars`: Number of stars the repository has received
- `createdAt`: Repository creation time in UTC (format: `yyyy-MM-dd'T'HH:mm:ss`)

## Future Enhancements

- [ ] Add cache expiration mechanism (periodic cache updates)
- [ ] Implement GitHub API token configuration (increase API rate limits)
- [ ] Add Redis caching layer
- [ ] Implement batch query endpoints
- [ ] Add more repository information fields (contributors, languages, branches, etc.)
- [ ] Implement paginated query for historical records
- [ ] Add repository update time tracking
- [ ] Implement webhook support for real-time updates

## Troubleshooting

### Database Connection Issues
- Ensure MySQL is running
- Verify database credentials in `application.yml`
- Check if database `github_repo_db` exists

### GitHub API Rate Limiting
- GitHub API has rate limits for unauthenticated requests
- Consider adding a GitHub personal access token in future versions

### Flyway Migration Issues
- If tables already exist, set `spring.flyway.baseline-on-migrate: true`
- Check `flyway_schema_history` table for migration status

## Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

MIT License

## Contact

If you have any questions or suggestions, please feel free to open an Issue or Pull Request.
