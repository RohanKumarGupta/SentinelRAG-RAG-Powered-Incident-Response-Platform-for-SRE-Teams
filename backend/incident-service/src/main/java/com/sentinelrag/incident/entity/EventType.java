package com.sentinelrag.incident.entity;

/**
 * Discriminates the kind of entry on an incident timeline.
 */
public enum EventType {

    /** General update / note. */
    UPDATE,

    /** Status transition record. */
    STATUS_CHANGE,

    /** Mitigation action taken. */
    MITIGATION,

    /** Root-cause analysis finding. */
    ROOT_CAUSE,

    /** Action item assigned during the incident. */
    ACTION_ITEM
}
