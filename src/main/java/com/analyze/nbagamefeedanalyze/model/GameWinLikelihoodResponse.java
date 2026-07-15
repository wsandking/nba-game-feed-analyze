package com.analyze.nbagamefeedanalyze.model;

import java.util.List;

public record GameWinLikelihoodResponse(
    String likelyWinnerTeamTricode,
    Integer confidencePercent,
    String summary,
    List<String> reasons) {}
