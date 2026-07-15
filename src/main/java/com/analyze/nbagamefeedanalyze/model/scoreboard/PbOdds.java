package com.analyze.nbagamefeedanalyze.model.scoreboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PbOdds {

  private String team;
  private Double odds;
  private Integer suspended;
}
