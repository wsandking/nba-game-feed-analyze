package com.analyze.nbagamefeedanalyze.service.cache;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class GameAdviceCache {

  private final Map<String, List<CachedGameAdvice>> adviceByGameId = new ConcurrentHashMap<>();

  public CachedGameAdvice store(String gameId, String advice) {
    CachedGameAdvice cachedAdvice = new CachedGameAdvice(gameId, Instant.now(), advice);
    adviceByGameId
        .computeIfAbsent(gameId, ignored -> new CopyOnWriteArrayList<>())
        .add(cachedAdvice);
    return cachedAdvice;
  }

  public Optional<CachedGameAdvice> getLatest(String gameId) {
    List<CachedGameAdvice> history = adviceByGameId.get(gameId);
    if (history == null || history.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(history.getLast());
  }

  public List<CachedGameAdvice> getHistory(String gameId) {
    List<CachedGameAdvice> history = adviceByGameId.get(gameId);
    return history == null ? List.of() : List.copyOf(history);
  }
}
