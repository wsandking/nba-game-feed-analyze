package com.analyze.nbagamefeedanalyze.util;

public final class NbaApiEndpoints {

  private NbaApiEndpoints() {}

  public static final String TODAY_GAME_LIST_URL =
      "https://cdn.nba.com/static/json/liveData/scoreboard/todaysScoreboard_00.json";

  public static final String PLAY_BY_PLAY_URL =
      "https://cdn.nba.com/static/json/liveData/playbyplay/playbyplay_%s.json";

  public static String playByPlayUrl(String gameId) {
    return PLAY_BY_PLAY_URL.formatted(gameId);
  }
}
