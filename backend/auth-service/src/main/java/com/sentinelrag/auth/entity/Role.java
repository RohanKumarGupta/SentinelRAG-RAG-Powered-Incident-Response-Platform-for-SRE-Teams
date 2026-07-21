package com.sentinelrag.auth.entity;

/**
 * Enumeration of user roles within the SentinelRAG platform.
 * <ul>
 *   <li><b>ADMIN</b> — Full platform access including user management</li>
 *   <li><b>RESPONDER</b> — Incident response team member with operational access</li>
 *   <li><b>VIEWER</b> — Read-only access to dashboards and reports</li>
 * </ul>
 */
public enum Role {
    ADMIN,
    RESPONDER,
    VIEWER
}
