package com.analyze.nbagamefeedanalyze.service.agent;

import com.analyze.nbagamefeedanalyze.model.gameaction.GameAction;
import java.util.ArrayList;
import java.util.List;

public interface GameAnalysisService {

  int GAME_ACTION_BATCH_SIZE = 20;

  String GAME_ACTION_SUMMARY_PROMPT =
      """
            You are an NBA game analyst.
            Review these play-by-play actions and provide a quick, plain-English summary of what is happening.
            Focus on score changes, momentum swings, important shots, fouls, turnovers, substitutions, and notable player impact.
            Keep the summary concise and useful for someone following the live game.
            """;

  String GAME_ADVICE_PROMPT =
      """
            You are an NBA game analyst advising someone watching live.
            Review the play-by-play actions provided and give concise, actionable advice about the game state.
            Focus on momentum, key players, scoring runs, foul trouble, likely next developments, and what matters most right now.
            """;

  default List<GameAnalysisResult> summarizeGameActions(
      String conversationId, List<GameAction> gameActions) {
    return splitIntoBatches(gameActions).stream()
        .map(batch -> summarizeGameActionBatch(conversationId, batch))
        .toList();
  }

  GameAnalysisResult summarizeGameActionBatch(String conversationId, List<GameAction> gameActions);

  GameAdviceResult requestGameAdvice(String conversationId, List<GameAction> gameActions);

  private List<List<GameAction>> splitIntoBatches(List<GameAction> gameActions) {
    if (gameActions == null || gameActions.isEmpty()) {
      return List.of();
    }

    List<List<GameAction>> batches = new ArrayList<>();
    for (int start = 0; start < gameActions.size(); start += GAME_ACTION_BATCH_SIZE) {
      int end = Math.min(start + GAME_ACTION_BATCH_SIZE, gameActions.size());
      batches.add(List.copyOf(gameActions.subList(start, end)));
    }
    return batches;
  }
}
