package com.analyze.nbagamefeedanalyze.service.scheduler;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

class GameFollowRegistryTest {

  @Test
  void followGameStartsOnlyOneFollowerForDuplicateGameId() {
    @SuppressWarnings("unchecked")
    ObjectProvider<GameFollower> gameFollowerProvider = mock(ObjectProvider.class);
    GameFollower gameFollower = mock(GameFollower.class);
    when(gameFollowerProvider.getObject()).thenReturn(gameFollower);

    GameFollowRegistry registry = new GameFollowRegistry(gameFollowerProvider);

    registry.followGame("0022400001");
    registry.followGame("0022400001");

    verify(gameFollowerProvider, times(1)).getObject();
    verify(gameFollower, times(1)).followGame("0022400001");
  }

  @Test
  void followGameStartsDifferentFollowersForDifferentGameIds() {
    @SuppressWarnings("unchecked")
    ObjectProvider<GameFollower> gameFollowerProvider = mock(ObjectProvider.class);
    GameFollower firstFollower = mock(GameFollower.class);
    GameFollower secondFollower = mock(GameFollower.class);
    when(gameFollowerProvider.getObject()).thenReturn(firstFollower, secondFollower);

    GameFollowRegistry registry = new GameFollowRegistry(gameFollowerProvider);

    registry.followGame("0022400001");
    registry.followGame("0022400002");

    verify(gameFollowerProvider, times(2)).getObject();
    verify(firstFollower).followGame("0022400001");
    verify(secondFollower).followGame("0022400002");
  }
}
