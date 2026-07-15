package com.analyze.nbagamefeedanalyze.model;

import java.util.List;

public record GameWinLikelihoodRequest(
    String gameId,
    String homeTeamTricode,
    String awayTeamTricode,
    Integer homeScore,
    Integer awayScore,
    Integer period,
    String gameClock,
    List<String> recentActions) {}
