package com.analyze.nbagamefeedanalyze.model.gameaction;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GameAction {

  private Integer actionNumber;
  private String clock;
  private String timeActual;
  private Integer period;
  private String periodType;
  private Integer teamId;
  private String teamTricode;
  private String actionType;
  private String subType;
  private String descriptor;
  private List<String> qualifiers;
  private Integer personId;
  private Double x;
  private Double y;
  private String area;
  private String areaDetail;
  private String side;
  private Double shotDistance;
  private Integer possession;
  private String scoreHome;
  private String scoreAway;
  private String edited;
  private Integer orderNumber;
  private Boolean isTargetScoreLastPeriod;
  private Integer xLegacy;
  private Integer yLegacy;
  private Integer isFieldGoal;
  private String shotResult;
  private Integer pointsTotal;
  private String description;
  private String playerName;
  private String playerNameI;
  private List<Integer> personIdsFilter;
  private String assistPlayerNameInitial;
  private Integer assistPersonId;
  private Integer assistTotal;
  private Integer shotActionNumber;
  private Integer reboundTotal;
  private Integer reboundDefensiveTotal;
  private Integer reboundOffensiveTotal;
  private String jumpBallRecoveredName;
  private Integer jumpBallRecoverdPersonId;
  private String jumpBallWonPlayerName;
  private Integer jumpBallWonPersonId;
  private String jumpBallLostPlayerName;
  private Integer jumpBallLostPersonId;
  private String stealPlayerName;
  private Integer stealPersonId;
  private String blockPlayerName;
  private Integer blockPersonId;
  private String foulDrawnPlayerName;
  private Integer foulDrawnPersonId;
  private Integer foulPersonalTotal;
  private Integer foulTechnicalTotal;
  private Integer turnoverTotal;
  private Integer officialId;
}
