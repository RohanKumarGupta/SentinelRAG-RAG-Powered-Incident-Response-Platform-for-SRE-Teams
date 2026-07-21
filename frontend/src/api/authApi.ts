import { setTokens, isDemoMode } from './client';
import { AuthResponse } from '../types';
import { mockLogin, mockRegister } from './mockData';
import { apiFetch } from './client';

export async function login(email: string, password: string): Promise<AuthResponse> {
  if (isDemoMode()) {
    const data = mockLogin(email, password);
    setTokens(data.accessToken, data.refreshToken);
    return data;
  }
  const data = await apiFetch<AuthResponse>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  });
  setTokens(data.accessToken, data.refreshToken);
  return data;
}

export async function register(email: string, password: string, fullName: string, teamName?: string): Promise<AuthResponse> {
  if (isDemoMode()) {
    const data = mockRegister(email, password, fullName);
    setTokens(data.accessToken, data.refreshToken);
    return data;
  }
  const data = await apiFetch<AuthResponse>('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify({ email, password, fullName, teamName: teamName || 'Platform Engineering' }),
  });
  setTokens(data.accessToken, data.refreshToken);
  return data;
}
