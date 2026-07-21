package com.sentinelrag.incident.entity;

/**
 * Lifecycle states for an incident. Transitions follow a forward-only
 * progression: DECLARED → INVESTIGATING → MITIGATED → RESOLVED.
 */
public enum IncidentStatus {

    /** Incident has been declared but investigation has not begun. */
    DECLARED,

    /** Active investigation is under way. */
    INVESTIGATING,

    /** Customer impact has been mitigated but root cause is pending. */
    MITIGATED,

    /** Incident is fully resolved and closed. */
    RESOLVED
}
