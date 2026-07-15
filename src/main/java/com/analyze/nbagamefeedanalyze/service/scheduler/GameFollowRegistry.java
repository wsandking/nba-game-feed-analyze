package com.analyze.nbagamefeedanalyze.service.scheduler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GameFollowRegistry {

  private final ObjectProvider<GameFollower> gameFollowerProvider;
  private final Map<String, GameFollower> followersByGameId = new ConcurrentHashMap<>();

  public void followGame(String gameId) {
    followersByGameId.computeIfAbsent(gameId, this::startFollower);
  }

  private GameFollower startFollower(String gameId) {
    GameFollower follower = gameFollowerProvider.getObject();
    follower.followGame(gameId);
    log.info("Registered game follower for game {}", gameId);
    return follower;
  }
}
