# ChessRank — The Grandmaster's Arena
Independent educational dashboard using Chess.com public data. Java 21 target, Spring Boot 3.5.8, Maven, JDBC, H2 or MySQL, vanilla HTML/CSS/JS.

## Run on Windows
Open the extracted ChessRank folder in VS Code. Use JDK 21 (recommended; Java 27 compatibility is not verified) and Maven. In PowerShell:

```powershell
java -version
mvn -version
mvn spring-boot:run
```
Open http://localhost:8080. Default H2 database persists in `data/`; no database installation needed. Internet is required for the first API fetch. Optionally set `$env:CHESS_USER_AGENT = 'ChessRank/1.0 (contact: your-email@example.com)'` before starting, replacing the address with your own.

## MySQL mode
Create the database in MySQL: `CREATE DATABASE chessrank CHARACTER SET utf8mb4;` then run:

```powershell
$env:DB_USER='root'
$env:DB_PASSWORD='your-password'
$env:SPRING_PROFILES_ACTIVE='mysql'
mvn spring-boot:run
```
Optional DB_URL overrides the default localhost URL. Never commit credentials. The app initializes its two tables automatically.

## Features
Six leaderboard categories, top-three podium, summary cards, top-five chart, filters and pagination, profile explorer, side-by-side player comparison, daily puzzle link, local watchlist, SQL-backed snapshot history, cached API responses and scheduled refresh every 15 minutes. Cached data may be older than the fetch time because Chess.com controls upstream caching. Historical charts start with the first successful sync; no fabricated historical data. Watchlist is browser-local, not account-based. No AI integration or authentication in this version.

## API
GET /api/leaderboards, /api/player/{username}, /api/player/{username}/stats, /api/puzzle, /api/history?category=live_blitz&username=example. Cache-backed responses include data, fetchedAt and stale. History is limited to 100 latest stored snapshots.

## Architecture
Browser -> Spring REST controller -> service -> Java HttpClient -> Chess.com. Jackson parses JSON; JdbcTemplate persists cache and snapshots with parameterized SQL. H2/MySQL schema is in schema.sql. No API key needed for public endpoints. Do not expose this development server publicly without adding appropriate rate limits and security.

## Verification
`mvn clean package` builds the runnable jar; `java -jar target/chessrank-1.0.0.jar` starts it. Verify all categories, profile search, compare, puzzle and watchlist; history should contain a snapshot after the first successful leaderboard fetch. JavaScript syntax was checked during generation; Maven build and live API integration were not executed in the generation environment.
