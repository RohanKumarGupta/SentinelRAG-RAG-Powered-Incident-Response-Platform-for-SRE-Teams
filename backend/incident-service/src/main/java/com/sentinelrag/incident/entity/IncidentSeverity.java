package com.sentinelrag.incident.entity;

/**
 * Severity levels for an incident, ordered from most critical to least.
 */
public enum IncidentSeverity {

    /** Critical — customer-facing outage, immediate response required. */
    SEV1,

    /** High — significant degradation, rapid response required. */
    SEV2,

    /** Medium — partial impact, response within SLA. */
    SEV3,

    /** Low — minor issue, informational. */
    SEV4
}
