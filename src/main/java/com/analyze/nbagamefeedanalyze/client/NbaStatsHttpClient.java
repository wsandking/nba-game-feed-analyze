package com.analyze.nbagamefeedanalyze.client;

import com.analyze.nbagamefeedanalyze.model.gameaction.PlayByPlayRoot;
import com.analyze.nbagamefeedanalyze.model.scoreboard.ScoreboardWrapper;
import com.analyze.nbagamefeedanalyze.util.NbaApiEndpoints;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class NbaStatsHttpClient {

  private static final String NBA_REFERER = "https://www.nba.com/";

  private final ObjectMapper objectMapper;
  private final HttpClient httpClient;

  public ScoreboardWrapper fetchTodayGameList() {
    HttpRequest request = buildGetRequest(URI.create(NbaApiEndpoints.TODAY_GAME_LIST_URL));

    try {
      HttpResponse<String> response =
          httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() < 200 || response.statusCode() >= 300) {
        throw new IllegalStateException(
            "NBA scoreboard request failed with status " + response.statusCode());
      }
      return objectMapper.readValue(response.body(), ScoreboardWrapper.class);
    } catch (JacksonException e) {
      throw new IllegalStateException("Unable to parse NBA scoreboard response", e);
    } catch (IOException e) {
      throw new IllegalStateException("Unable to call NBA scoreboard endpoint", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("NBA scoreboard request interrupted", e);
    }
  }

  public PlayByPlayRoot fetchPlayByPlay(String gameId) {
    HttpRequest request = buildGetRequest(URI.create(NbaApiEndpoints.playByPlayUrl(gameId)));

    try {
      HttpResponse<String> response =
          httpClient.send(request, HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() < 200 || response.statusCode() >= 300) {
        throw new IllegalStateException(
            "NBA scoreboard request failed with status " + response.statusCode());
      }
      return objectMapper.readValue(response.body(), PlayByPlayRoot.class);
    } catch (JacksonException e) {
      throw new IllegalStateException("Unable to parse NBA play-by-play response", e);
    } catch (IOException e) {
      throw new IllegalStateException("Unable to call NBA scoreboard endpoint", e);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("NBA scoreboard request interrupted", e);
    }
  }

  private HttpRequest buildGetRequest(URI uri) {
    return HttpRequest.newBuilder()
        .uri(uri)
        .timeout(Duration.ofSeconds(15))
        .header("User-Agent", "nba-game-feed-analyze/0.1")
        .header("Referer", NBA_REFERER)
        .GET()
        .build();
  }
}
