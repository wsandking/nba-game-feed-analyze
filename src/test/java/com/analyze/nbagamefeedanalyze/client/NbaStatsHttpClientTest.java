package com.analyze.nbagamefeedanalyze.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.analyze.nbagamefeedanalyze.model.gameaction.PlayByPlayRoot;
import com.analyze.nbagamefeedanalyze.model.scoreboard.ScoreboardWrapper;
import com.analyze.nbagamefeedanalyze.util.NbaApiEndpoints;
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import tools.jackson.core.JacksonException;

@SpringBootTest(
    properties = {
      "spring.ai.deepseek.api-key=test-api-key",
      "spring.task.scheduling.enabled=false"
    })
class NbaStatsHttpClientTest {

  private static final String SCOREBOARD_JSON =
      """
            {
              "scoreboard": {
                "games": [
                  {
                    "gameId": "0022400001",
                    "gameStatus": 2,
                    "gameStatusText": "Q2"
                  }
                ]
              }
            }
            """;

  private static final String PLAY_BY_PLAY_JSON =
      """
            {
              "game": {
                "gameId": "0022400001",
                "actions": [
                  {
                    "actionNumber": 1,
                    "period": 1,
                    "clock": "PT11M45.00S",
                    "description": "Jump Ball"
                  }
                ]
              }
            }
            """;

  @Autowired private NbaStatsHttpClient nbaStatsHttpClient;

  @MockitoBean private HttpClient httpClient;

  @MockitoBean private ChatClient chatClient;

  @AfterEach
  void clearInterruptedStatus() {
    Thread.interrupted();
  }

  @Test
  void fetchTodayGameListReturnsParsedScoreboardOnSuccessfulResponse() throws Exception {
    whenSendReturns(response(200, SCOREBOARD_JSON));

    ScoreboardWrapper scoreboardWrapper = nbaStatsHttpClient.fetchTodayGameList();

    assertThat(scoreboardWrapper.getScoreboard().getGames())
        .singleElement()
        .satisfies(
            game -> {
              assertThat(game.getGameId()).isEqualTo("0022400001");
              assertThat(game.getGameStatusText()).isEqualTo("Q2");
            });
    HttpRequest request = sentRequest();
    assertThat(request.uri().toString()).isEqualTo(NbaApiEndpoints.TODAY_GAME_LIST_URL);
    assertThat(request.headers().firstValue("Referer")).hasValue("https://www.nba.com/");
  }

  @Test
  void fetchTodayGameListRejectsNonSuccessfulResponse() throws Exception {
    whenSendReturns(response(500, "{}"));

    assertThatThrownBy(() -> nbaStatsHttpClient.fetchTodayGameList())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("NBA scoreboard request failed with status 500");
  }

  @Test
  void fetchTodayGameListWrapsIoException() throws Exception {
    whenSendThrows(new IOException("network down"));

    assertThatThrownBy(() -> nbaStatsHttpClient.fetchTodayGameList())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Unable to call NBA scoreboard endpoint")
        .hasCauseInstanceOf(IOException.class);
  }

  @Test
  void fetchTodayGameListWrapsMalformedPayload() throws Exception {
    whenSendReturns(response(200, "{not-json"));

    assertThatThrownBy(() -> nbaStatsHttpClient.fetchTodayGameList())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Unable to parse NBA scoreboard response")
        .hasCauseInstanceOf(JacksonException.class);
  }

  @Test
  void fetchTodayGameListRestoresInterruptStatusAndWrapsInterruptedException() throws Exception {
    whenSendThrows(new InterruptedException("interrupted"));

    assertThatThrownBy(() -> nbaStatsHttpClient.fetchTodayGameList())
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("NBA scoreboard request interrupted")
        .hasCauseInstanceOf(InterruptedException.class);
    assertThat(Thread.currentThread().isInterrupted()).isTrue();
  }

  @Test
  void fetchPlayByPlayReturnsParsedActionsOnSuccessfulResponse() throws Exception {
    whenSendReturns(response(200, PLAY_BY_PLAY_JSON));

    PlayByPlayRoot playByPlayRoot = nbaStatsHttpClient.fetchPlayByPlay("0022400001");

    assertThat(playByPlayRoot.getGame().getGameId()).isEqualTo("0022400001");
    assertThat(playByPlayRoot.getGame().getActions())
        .singleElement()
        .satisfies(
            action -> {
              assertThat(action.getActionNumber()).isEqualTo(1);
              assertThat(action.getDescription()).isEqualTo("Jump Ball");
            });
    HttpRequest request = sentRequest();
    assertThat(request.uri().toString()).isEqualTo(NbaApiEndpoints.playByPlayUrl("0022400001"));
    assertThat(request.headers().firstValue("Referer")).hasValue("https://www.nba.com/");
  }

  @Test
  void fetchPlayByPlayRejectsNonSuccessfulResponse() throws Exception {
    whenSendReturns(response(404, "{}"));

    assertThatThrownBy(() -> nbaStatsHttpClient.fetchPlayByPlay("missing-game"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("NBA scoreboard request failed with status 404");
  }

  @Test
  void fetchPlayByPlayWrapsIoException() throws Exception {
    whenSendThrows(new IOException("network down"));

    assertThatThrownBy(() -> nbaStatsHttpClient.fetchPlayByPlay("0022400001"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Unable to call NBA scoreboard endpoint")
        .hasCauseInstanceOf(IOException.class);
  }

  @Test
  void fetchPlayByPlayWrapsMalformedPayload() throws Exception {
    whenSendReturns(response(200, "{not-json"));

    assertThatThrownBy(() -> nbaStatsHttpClient.fetchPlayByPlay("0022400001"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Unable to parse NBA play-by-play response")
        .hasCauseInstanceOf(JacksonException.class);
  }

  @Test
  void fetchPlayByPlayRestoresInterruptStatusAndWrapsInterruptedException() throws Exception {
    whenSendThrows(new InterruptedException("interrupted"));

    assertThatThrownBy(() -> nbaStatsHttpClient.fetchPlayByPlay("0022400001"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("NBA scoreboard request interrupted")
        .hasCauseInstanceOf(InterruptedException.class);
    assertThat(Thread.currentThread().isInterrupted()).isTrue();
  }

  private void whenSendReturns(HttpResponse<String> response)
      throws IOException, InterruptedException {
    when(httpClient.send(
            any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
        .thenReturn(response);
  }

  private void whenSendThrows(Exception exception) throws IOException, InterruptedException {
    when(httpClient.send(
            any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
        .thenThrow(exception);
  }

  private HttpResponse<String> response(int statusCode, String body) {
    @SuppressWarnings("unchecked")
    HttpResponse<String> response = mock(HttpResponse.class);
    when(response.statusCode()).thenReturn(statusCode);
    when(response.body()).thenReturn(body);
    return response;
  }

  private HttpRequest sentRequest() throws IOException, InterruptedException {
    ArgumentCaptor<HttpRequest> requestCaptor = ArgumentCaptor.forClass(HttpRequest.class);
    org.mockito.Mockito.verify(httpClient)
        .send(requestCaptor.capture(), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any());
    return requestCaptor.getValue();
  }
}
