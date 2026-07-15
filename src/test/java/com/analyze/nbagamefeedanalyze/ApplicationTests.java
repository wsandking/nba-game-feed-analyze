package com.analyze.nbagamefeedanalyze;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(
    properties = {
      "spring.ai.deepseek.api-key=test-api-key",
      "spring.task.scheduling.enabled=false"
    })
class ApplicationTests {

  @MockitoBean private ChatClient chatClient;

  @Test
  void contextLoads() {}
}
