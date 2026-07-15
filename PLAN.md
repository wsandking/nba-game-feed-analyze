# NBA Play-By-Play Game Analysis Plan

## Goal

Build a Spring Boot service that can discover NBA games, fetch rich play-by-play data for a selected game, digest incremental changes from `game.actions`, and use Spring AI to explain what is happening in the game.

## Baseline

- Entry point exists at `src/main/java/com/analyze/nbagamefeedanalyze/Application.java`.
- `GameController` exposes the current `/games` API backed by `GameService`.
- `NbaStatsHttpClient` fetches today's scoreboard and maps it into `ScoreboardWrapper`.
- `NbaApiEndpoints` exposes the NBA CDN scoreboard URL:
  - `https://cdn.nba.com/static/json/liveData/scoreboard/todaysScoreboard_00.json`
- Scoreboard models exist for `Meta`, `Scoreboard`, `ScoreboardWrapper`, and `Game`.
- Spring Boot 4 uses Jackson 3, and `CommonLib` customizes Boot's `JsonMapper`.
- Spring AI OpenAI support is included through the Spring AI BOM and `spring-ai-starter-model-openai`.

## High-Level Architecture

```mermaid
flowchart LR
    caller[API Caller] --> controller[GameController]
    controller --> gameService[GameService]
    gameService --> nbaClient[NbaStatsHttpClient]
    nbaClient --> scoreboardFeed[NBA Scoreboard Feed]
    nbaClient --> playByPlayFeed[NBA PlayByPlay Feed]
    gameService --> actionDiff[Action Diff]
    actionDiff --> gameContext[Rolling Game Context]
    gameContext --> springAi[Spring AI]
    springAi --> insight[Game Insight]
```

## Phase 1: Foundation

- Keep the scoreboard endpoint as the game discovery API.
- Add the NBA play-by-play endpoint template:
  - `https://cdn.nba.com/static/json/liveData/playbyplay/playbyplay_{gameId}.json`
- Add models for the play-by-play response:
  - wrapper/root with `meta` and `game`
  - play-by-play game with `gameId` and `actions`
  - action/event model with key fields such as `actionNumber`, `orderNumber`, `clock`, `period`, `actionType`, `subType`, `description`, scores, team, player, shot, foul, rebound, and assist details.
- Add a client method to fetch play-by-play by `gameId`.
- Add an API route to fetch full play-by-play for a game, such as `/games/{gameId}/play-by-play`.
- Add an API route to return the latest known event from a game, derived from the last or highest `orderNumber` action.
- Add structured logs for provider calls and parsing failures.

## Phase 2: Incremental Action Digest

- Treat each play-by-play response as a full snapshot of `game.actions`.
- Track a per-game cursor in memory using the highest processed `orderNumber`.
- On each fetch, filter actions where `orderNumber` is greater than the cursor.
- Sort new actions by `orderNumber` before processing.
- Store a rolling in-memory context per game with recent actions, current score, period, and clock.
- Stop tracking a game after the scoreboard reports `gameStatus == 3`, after one final play-by-play fetch to process remaining actions.

## Phase 3: Spring AI Game Understanding

- Add a `GameAnalysisService` that uses Spring AI to answer questions about the current game state.
- Provide compact prompt context:
  - game id
  - score
  - period and clock
  - recent actions
  - optional user question
- Add an endpoint such as `/games/{gameId}/insight` to ask for a short explanation of what is happening.
- Trigger AI manually first; later consider automatic triggers for lead changes, scoring runs, technical fouls, timeouts, and end-of-period summaries.

## Do First (Ordered)

1. Add play-by-play endpoint constants and client method.
2. Add play-by-play model classes based on `Sample/PlayByPlayData.json`.
3. Expose a route to fetch full play-by-play by `gameId`.
4. Add latest-event extraction using `orderNumber`.
5. Add in-memory incremental digest state for tracked games.
6. Add Spring AI `GameAnalysisService` and a manual insight route.
7. Add tests around action ordering, cursor updates, and final-game stop behavior.

## Early Decisions to Lock

- Whether the first play-by-play route returns raw provider data or typed model data.
- Polling interval for live game tracking.
- How many recent actions to keep in rolling context for Spring AI prompts.
- Whether cursors stay in memory for Phase 1 or move to persistence later.
