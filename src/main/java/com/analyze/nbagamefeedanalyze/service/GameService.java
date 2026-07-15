package com.analyze.nbagamefeedanalyze.service;

import com.analyze.nbagamefeedanalyze.client.NbaStatsHttpClient;
import com.analyze.nbagamefeedanalyze.exception.InvalidRequestException;
import com.analyze.nbagamefeedanalyze.model.scoreboard.Game;
import com.analyze.nbagamefeedanalyze.service.scheduler.GameFollowRegistry;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GameService {

  private final NbaStatsHttpClient nbaStatsHttpClient;
  private final GameFollowRegistry gameFollowRegistry;

  public List<Game> getGames() {
    return nbaStatsHttpClient.fetchTodayGameList().getScoreboard().getGames();
  }

  public void followGames(List<String> gameIds) {
    if (gameIds == null || gameIds.isEmpty()) {
      throw new InvalidRequestException("At least one game ID is required");
    }

    log.info("Follow games requested for {}", gameIds);
    gameIds.stream().map(this::normalizeGameId).distinct().forEach(gameFollowRegistry::followGame);
  }

  private String normalizeGameId(String gameId) {
    if (gameId == null || gameId.isBlank()) {
      throw new InvalidRequestException("Game ID must not be blank");
    }
    return gameId.trim();
  }
}
