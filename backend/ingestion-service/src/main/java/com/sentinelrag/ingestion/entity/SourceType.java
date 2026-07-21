package com.sentinelrag.ingestion.entity;

/**
 * Enumeration of supported document source types.
 */
public enum SourceType {
    RUNBOOK,
    POSTMORTEM,
    SLACK_THREAD,
    GIT_COMMIT,
    CONFLUENCE,
    OTHER
}
