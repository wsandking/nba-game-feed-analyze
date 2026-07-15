package com.analyze.nbagamefeedanalyze.model.scoreboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerLeader {

  private Long personId;
  private String name;
  private String jerseyNum;
  private String position;
  private String teamTricode;
  private String playerSlug;
  private Integer points;
  private Integer rebounds;
  private Integer assists;
}
