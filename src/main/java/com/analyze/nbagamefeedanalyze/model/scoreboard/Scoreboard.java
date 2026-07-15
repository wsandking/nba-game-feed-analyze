package com.analyze.nbagamefeedanalyze.model.scoreboard;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Scoreboard {

  private String gameDate;
  private String leagueId;
  private String leagueName;
  private List<Game> games;
}
