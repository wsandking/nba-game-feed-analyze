package com.analyze.nbagamefeedanalyze.service.agent;

import com.analyze.nbagamefeedanalyze.model.gameaction.GameAction;
import com.analyze.nbagamefeedanalyze.util.TextNormalizer;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.deepseek.DeepSeekAssistantMessage;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeepSeekGameAnalysisService implements GameAnalysisService {

  private final ChatClient chatClient;

  @Override
  public GameAnalysisResult summarizeGameActionBatch(
      String conversationId, List<GameAction> gameActions) {
    String prompt = formatGameActions(gameActions);
    log.info("DeepSeek game analysis prompt:\n{}", prompt);

    StringBuilder reasoningBuilder = new StringBuilder();

    ChatResponse finalResponse =
        chatClient
            .prompt()
            .system(GAME_ACTION_SUMMARY_PROMPT)
            .user(prompt)
            .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
            .stream()
            .chatResponse()
            .doOnNext(
                chunk -> {
                  String reasoningDelta = extractReasoningDelta(chunk);
                  if (reasoningDelta != null && !reasoningDelta.isEmpty()) {
                    String normalizedReasoning = normalizeModelText(reasoningDelta);
                    reasoningBuilder.append(normalizedReasoning);
                    log.info("DeepSeek thinking: {}", normalizedReasoning);
                  }
                })
            .blockLast();

    if (finalResponse != null) {
      logCacheUsage(finalResponse);
    }

    String reasoningContent = normalizeModelText(reasoningBuilder.toString());
    if (reasoningContent.isEmpty() && finalResponse != null) {
      String finalReasoning = extractReasoningDelta(finalResponse);
      reasoningContent = normalizeModelText(finalReasoning == null ? "" : finalReasoning);
    }

    log.info("DeepSeek game analysis reasoning:\n{}", reasoningContent);
    return new GameAnalysisResult(reasoningContent);
  }

  @Override
  public GameAdviceResult requestGameAdvice(String conversationId, List<GameAction> gameActions) {
    String prompt = formatGameActionsForAdvice(gameActions);
    log.info("DeepSeek game advice prompt:\n{}", prompt);

    ChatResponse chatResponse =
        chatClient
            .prompt()
            .system(GAME_ADVICE_PROMPT)
            .user(prompt)
            .advisors(
                advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId + "-advice"))
            .call()
            .chatResponse();

    logCacheUsage(chatResponse);

    String advice = normalizeModelText(extractResponseText(chatResponse));
    log.info("DeepSeek game advice response:\n{}", advice);
    return new GameAdviceResult(advice);
  }

  private String normalizeModelText(String text) {
    return TextNormalizer.toAsciiPunctuation(text);
  }

  private String extractResponseText(ChatResponse chatResponse) {
    if (chatResponse == null
        || chatResponse.getResult() == null
        || chatResponse.getResult().getOutput() == null) {
      throw new IllegalStateException("DeepSeek returned an empty advice response");
    }

    String advice = chatResponse.getResult().getOutput().getText();
    return advice == null ? "" : advice;
  }

  private String extractReasoningDelta(ChatResponse chatResponse) {
    if (chatResponse == null || chatResponse.getResult() == null) {
      return null;
    }

    if (chatResponse.getResult().getOutput() instanceof DeepSeekAssistantMessage assistantMessage) {
      return assistantMessage.getReasoningContent();
    }

    return null;
  }

  private void logCacheUsage(ChatResponse chatResponse) {
    Usage usage = chatResponse.getMetadata().getUsage();
    if (usage == null) {
      return;
    }

    log.info(
        "DeepSeek token usage: prompt={}, completion={}, cacheRead={}, cacheWrite={}",
        usage.getPromptTokens(),
        usage.getCompletionTokens(),
        usage.getCacheReadInputTokens(),
        usage.getCacheWriteInputTokens());
  }

  private String formatGameActions(List<GameAction> gameActions) {
    return formatActionLines(gameActions, "Summarize this batch of NBA play-by-play actions:\n");
  }

  private String formatGameActionsForAdvice(List<GameAction> gameActions) {
    return formatActionLines(
        gameActions, "Provide live game advice based on these NBA play-by-play actions:\n");
  }

  private String formatActionLines(List<GameAction> gameActions, String header) {
    StringBuilder prompt = new StringBuilder(header);
    for (GameAction action : gameActions) {
      prompt
          .append("- ")
          .append("P")
          .append(action.getPeriod())
          .append(" ")
          .append(action.getClock())
          .append(" [")
          .append(action.getScoreAway())
          .append("-")
          .append(action.getScoreHome())
          .append("] ")
          .append(action.getDescription())
          .append("\n");
    }
    return prompt.toString();
  }
}
