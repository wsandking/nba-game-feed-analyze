package com.analyze.nbagamefeedanalyze.service.scheduler;

import com.analyze.nbagamefeedanalyze.client.NbaStatsHttpClient;
import com.analyze.nbagamefeedanalyze.model.gameaction.GameAction;
import com.analyze.nbagamefeedanalyze.model.gameaction.PlayByPlayRoot;
import com.analyze.nbagamefeedanalyze.service.agent.GameAdviceResult;
import com.analyze.nbagamefeedanalyze.service.agent.GameAnalysisService;
import com.analyze.nbagamefeedanalyze.service.cache.GameAdviceCache;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ScheduledFuture;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.stereotype.Service;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
@RequiredArgsConstructor
@Slf4j
// This is a prototype bean that will be new whenever a game id is passed in,
// it will be used to pull the game feed and store the last seen action number
// it needs to pull the game periodically untill game is over
// it will keep a track of seen actions and save them locally now, later will likely be save on
// kafka/redis etc
public class GameFollower {

  private final NbaStatsHttpClient nbaStatsHttpClient;
  private final TaskScheduler taskScheduler;
  private final GameAnalysisService gameAnalysisService;
  private final GameAdviceCache gameAdviceCache;

  private String gameId;
  private ScheduledFuture<?> scheduledFuture;
  private final Map<Integer, GameAction> gameActionCache = new TreeMap<>();
  private Instant followerStartedAt;
  private Instant lastAdviceRequestedAt;

  @Value("${nba.feed.poll-interval-ms:5000}")
  private long pollIntervalMs;

  @Value("${nba.feed.advice-interval-ms:300000}")
  private long adviceIntervalMs;

  public void followGame(String gameId) {
    if (scheduledFuture != null) {
      throw new IllegalStateException("GameFollower is already following game " + this.gameId);
    }

    this.gameId = gameId;
    this.followerStartedAt = Instant.now();
    this.lastAdviceRequestedAt = null;
    log.info(
        "Starting game follower for game {} (poll every {}ms, advice every {}ms)",
        gameId,
        pollIntervalMs,
        adviceIntervalMs);
    this.scheduledFuture =
        taskScheduler.scheduleWithFixedDelay(
            this::pullGameFeedSafely, Duration.ofMillis(pollIntervalMs));
  }

  private void pullGameFeed() {
    PlayByPlayRoot playByPlayRoot = nbaStatsHttpClient.fetchPlayByPlay(gameId);
    List<GameAction> actions = playByPlayRoot.getGame().getActions();

    actions.stream()
        .filter(action -> action.getActionNumber() != null)
        .filter(action -> gameActionCache.putIfAbsent(action.getActionNumber(), action) == null)
        .forEach(action -> log.debug("{}: {}", gameId, action.getDescription()));

    maybeRequestGameAdvice();

    if (hasGameEnded(actions)) {
      stopFollowing();
    }
  }

  private void pullGameFeedSafely() {
    try {
      pullGameFeed();
    } catch (RuntimeException ex) {
      log.warn("Unable to pull play-by-play feed for game {}", gameId, ex);
    }
  }

  private void maybeRequestGameAdvice() {
    if (!isAdviceDue() || gameActionCache.isEmpty()) {
      return;
    }

    lastAdviceRequestedAt = Instant.now();
    List<GameAction> actions = new ArrayList<>(gameActionCache.values());
    log.info("Requesting DeepSeek advice for game {} with {} actions", gameId, actions.size());

    try {
      GameAdviceResult advice = gameAnalysisService.requestGameAdvice(gameId, actions);
      gameAdviceCache.store(gameId, advice.advice());
      log.info("Game {} advice:\n{}", gameId, advice.advice());
    } catch (RuntimeException ex) {
      log.warn("Unable to request DeepSeek advice for game {}", gameId, ex);
    }
  }

  private boolean isAdviceDue() {
    Instant baseline = lastAdviceRequestedAt != null ? lastAdviceRequestedAt : followerStartedAt;
    return Duration.between(baseline, Instant.now()).toMillis() >= adviceIntervalMs;
  }

  private boolean hasGameEnded(List<GameAction> actions) {
    return actions.stream().map(GameAction::getDescription).anyMatch("GAME END"::equalsIgnoreCase);
  }

  private void stopFollowing() {
    if (scheduledFuture != null && !scheduledFuture.isCancelled()) {
      scheduledFuture.cancel(false);
      log.info("Stopped following game {} because GAME END was received", gameId);
    }
  }
}
