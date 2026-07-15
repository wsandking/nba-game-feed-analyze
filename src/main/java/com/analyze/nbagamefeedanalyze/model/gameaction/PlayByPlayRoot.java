package com.analyze.nbagamefeedanalyze.model.gameaction;

import com.analyze.nbagamefeedanalyze.model.scoreboard.Meta;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlayByPlayRoot {

  private Meta meta;
  private PlayByPlayGame game;
}
