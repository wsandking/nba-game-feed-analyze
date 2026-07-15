package com.analyze.nbagamefeedanalyze.service.cache;

import java.time.Instant;

public record CachedGameAdvice(String gameId, Instant generatedAt, String advice) {}
