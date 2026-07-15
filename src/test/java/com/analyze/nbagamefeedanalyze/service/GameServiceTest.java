package com.analyze.nbagamefeedanalyze.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.analyze.nbagamefeedanalyze.client.NbaStatsHttpClient;
import com.analyze.nbagamefeedanalyze.exception.InvalidRequestException;
import com.analyze.nbagamefeedanalyze.service.scheduler.GameFollowRegistry;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameServiceTest {

  private final NbaStatsHttpClient nbaStatsHttpClient = mock(NbaStatsHttpClient.class);
  private final GameFollowRegistry gameFollowRegistry = mock(GameFollowRegistry.class);
  private final GameService gameService = new GameService(nbaStatsHttpClient, gameFollowRegistry);

  @Test
  void followGamesNormalizesAndDeduplicatesGameIds() {
    gameService.followGames(List.of(" 0022400001 ", "0022400001", "0022400002"));

    verify(gameFollowRegistry).followGame("0022400001");
    verify(gameFollowRegistry).followGame("0022400002");
  }

  @Test
  void followGamesRejectsEmptyList() {
    assertThatThrownBy(() -> gameService.followGames(List.of()))
        .isInstanceOf(InvalidRequestException.class)
        .hasMessage("At least one game ID is required");

    verifyNoInteractions(gameFollowRegistry);
  }

  @Test
  void followGamesRejectsBlankGameId() {
    assertThatThrownBy(() -> gameService.followGames(List.of(" ")))
        .isInstanceOf(InvalidRequestException.class)
        .hasMessage("Game ID must not be blank");

    verifyNoInteractions(gameFollowRegistry);
  }
}
