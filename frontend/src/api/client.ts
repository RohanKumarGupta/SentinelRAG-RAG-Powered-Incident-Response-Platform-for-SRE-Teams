import { AuthResponse } from '../types';
import { mockLogin, mockRegister } from './mockData';

const DEMO_MODE = true; // Uses mock data — no backend needed

const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

let accessToken: string | null = null;
let refreshToken: string | null = localStorage.getItem('refreshToken');

export function setTokens(access: string, refresh: string) {
  accessToken = access;
  refreshToken = refresh;
  localStorage.setItem('refreshToken', refresh);
}

export function clearTokens() {
  accessToken = null;
  refreshToken = null;
  localStorage.removeItem('refreshToken');
}

export function getAccessToken() { return accessToken; }
export function getRefreshToken() { return refreshToken; }
export function isDemoMode() { return DEMO_MODE; }

async function tryRefresh(): Promise<boolean> {
  if (DEMO_MODE) {
    accessToken = 'mock-refreshed-token';
    return true;
  }
  if (!refreshToken) return false;
  try {
    const res = await fetch(`${BASE_URL}/api/auth/refresh`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ refreshToken }),
    });
    if (res.ok) {
      const data: AuthResponse = await res.json();
      setTokens(data.accessToken, data.refreshToken);
      return true;
    }
  } catch {}
  clearTokens();
  return false;
}

export async function apiFetch<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> || {}),
  };
  if (accessToken) headers['Authorization'] = `Bearer ${accessToken}`;

  let res = await fetch(`${BASE_URL}${path}`, { ...options, headers });

  if (res.status === 401 && refreshToken) {
    const ok = await tryRefresh();
    if (ok) {
      headers['Authorization'] = `Bearer ${accessToken}`;
      res = await fetch(`${BASE_URL}${path}`, { ...options, headers });
    }
  }

  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: res.statusText }));
    throw new Error(err.error || err.message || `HTTP ${res.status}`);
  }
  return res.json();
}

export async function apiFormFetch<T>(path: string, formData: FormData): Promise<T> {
  const headers: Record<string, string> = {};
  if (accessToken) headers['Authorization'] = `Bearer ${accessToken}`;

  const res = await fetch(`${BASE_URL}${path}`, {
    method: 'POST',
    headers,
    body: formData,
  });

  if (!res.ok) {
    const err = await res.json().catch(() => ({ error: res.statusText }));
    throw new Error(err.error || `HTTP ${res.status}`);
  }
  return res.json();
}

export function getBaseUrl() { return BASE_URL; }
export function getWsBaseUrl() {
  return (import.meta.env.VITE_WS_BASE_URL || 'ws://localhost:8080');
}
