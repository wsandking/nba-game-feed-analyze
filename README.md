# NBA Game Feed Analyze

Spring Boot service for listing today's NBA games, following live play-by-play feeds, and asking DeepSeek for periodic game analysis.

## What It Does

- Fetches today's scoreboard from the NBA live data CDN.
- Starts a background follower for one or more game IDs.
- Polls each followed game's play-by-play feed on a fixed interval.
- Deduplicates actions by NBA action number while a follower is running.
- Requests DeepSeek advice periodically using Spring AI and stores advice in an in-memory cache.
- Stops following a game when a play-by-play action with description `GAME END` is received.

## Tech Stack

- Java 25
- Maven
- Spring Boot 4
- Spring AI DeepSeek starter
- Java `HttpClient`
- Jackson
- JUnit 6, Mockito, AssertJ
- Spotless with Google Java Format

## Prerequisites

- JDK 25
- Maven available in `PATH`
- A DeepSeek API key exposed as `DEEPSEEK_API_KEY`

## Configuration

Runtime configuration lives in `src/main/resources/application.yml`.

```yaml
server:
  port: 8080
  servlet:
    context-path: /api/nba

spring:
  ai:
    deepseek:
      api-key: ${DEEPSEEK_API_KEY}
      base-url: https://api.deepseek.com
      chat:
        model: deepseek-v4-pro

nba:
  feed:
    poll-interval-ms: 5000
    advice-interval-ms: 300000
```

The default API base path is `http://localhost:8080/api/nba`.

## Run Locally

Set the DeepSeek API key before starting the app.

PowerShell:

```powershell
$env:DEEPSEEK_API_KEY = "your-api-key"
mvn spring-boot:run
```

Bash:

```bash
export DEEPSEEK_API_KEY="your-api-key"
mvn spring-boot:run
```

## API

### List Today's Games

```http
GET /api/nba/games
```

Returns the `games` array from the NBA live scoreboard response.

Example:

```bash
curl http://localhost:8080/api/nba/games
```

### Follow Games

```http
POST /api/nba/follow-games
Content-Type: application/json

["0022400001", "0022400002"]
```

Starts one background follower per unique game ID. Blank game IDs and empty requests are rejected.

Example:

```bash
curl -X POST http://localhost:8080/api/nba/follow-games \
  -H "Content-Type: application/json" \
  -d '["0022400001"]'
```

## Implementation Notes

- `GameController` exposes the REST endpoints.
- `GameService` validates follow requests, trims game IDs, deduplicates them, and delegates to the follower registry.
- `NbaStatsHttpClient` calls NBA CDN endpoints for the scoreboard and play-by-play JSON.
- `GameFollowRegistry` keeps one active `GameFollower` per game ID.
- `GameFollower` polls play-by-play data, keeps an in-memory action cache, requests DeepSeek advice on the configured interval, and stops at game end.
- `DeepSeekGameAnalysisService` uses Spring AI `ChatClient` to call DeepSeek for summaries and advice.
- `GameAdviceCache` stores generated advice in memory for the life of the process.

## External APIs

The service reads public NBA live data endpoints:

- Today's scoreboard: `https://cdn.nba.com/static/json/liveData/scoreboard/todaysScoreboard_00.json`
- Play-by-play: `https://cdn.nba.com/static/json/liveData/playbyplay/playbyplay_{gameId}.json`

DeepSeek is called through Spring AI using the configured `spring.ai.deepseek.*` properties.

## Build And Test

Run the test suite:

```bash
mvn clean test
```

Apply formatting:

```bash
mvn spotless:apply
```

Build the application:

```bash
mvn clean package
```

## Tests

- `ApplicationTests` verifies the Spring context loads with scheduling disabled.
- `NbaStatsHttpClientTest` covers scoreboard and play-by-play parsing plus HTTP failure paths.
- `GameServiceTest` covers follow request validation, trimming, and deduplication.
- `GameFollowRegistryTest` verifies that duplicate game IDs reuse a single follower.

## Current Limitations

- Followed game actions and generated advice are stored only in memory.
- There are no read endpoints yet for cached advice or follower status.
- Background followers are local to a single application process.
- The app depends on live NBA CDN responses and DeepSeek availability at runtime.
- `GameWinLikelihoodRequest` and `GameWinLikelihoodResponse` are placeholders and are not wired into the current API.
