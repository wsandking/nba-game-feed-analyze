package com.analyze.nbagamefeedanalyze.model.scoreboard;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Team {

  private Long teamId;
  private String teamName;
  private String teamCity;
  private String teamTricode;
  private Integer wins;
  private Integer losses;
  private Integer score;
  private Integer seed;
  private String inBonus;
  private Integer timeoutsRemaining;
  private List<Period> periods;
}
