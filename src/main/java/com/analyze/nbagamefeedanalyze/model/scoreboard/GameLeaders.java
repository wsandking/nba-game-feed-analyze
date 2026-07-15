package com.analyze.nbagamefeedanalyze.model.scoreboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GameLeaders {

  private PlayerLeader homeLeaders;
  private PlayerLeader awayLeaders;
}
