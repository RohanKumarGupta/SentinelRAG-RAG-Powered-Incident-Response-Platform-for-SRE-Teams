package com.sentinelrag.postmortem.dto;

public record UpdatePostmortemRequest(
    String summary,
    String timelineSummary,
    String rootCause,
    String contributingFactors,
    String actionItems,
    String lessonsLearned
) {}
