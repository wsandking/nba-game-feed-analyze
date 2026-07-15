package com.analyze.nbagamefeedanalyze.model.scoreboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Game {

  private String gameId;
  private String gameCode;
  private Integer gameStatus;
  private String gameStatusText;
  private Integer period;
  private String gameClock;
  private String gameTimeUTC;
  private String gameEt;
  private Integer regulationPeriods;
  private Boolean ifNecessary;
  private String seriesGameNumber;
  private String gameLabel;
  private String gameSubLabel;
  private String seriesText;
  private String seriesConference;
  private String poRoundDesc;
  private String gameSubtype;
  private Boolean isNeutral;
  private Team homeTeam;
  private Team awayTeam;
  private GameLeaders gameLeaders;
  private PbOdds pbOdds;
}
