package com.analyze.nbagamefeedanalyze.model.scoreboard;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Meta {

  private Integer version;
  private String request;
  private String time;
  private Integer code;
}
