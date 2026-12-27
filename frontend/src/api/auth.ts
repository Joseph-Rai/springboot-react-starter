import client, { getData, type ApiResponse } from './client';

export interface UserResponse {
  id: number;
  username: string;
  name: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export const authApi = {
  login: async (payload: LoginRequest): Promise<UserResponse> => {
    const { data } = await client.post<ApiResponse<UserResponse>>('/v1/auth/login', payload);
    return data.data;
  },

  logout: async (): Promise<void> => {
    await client.post<ApiResponse<void>>('/v1/auth/logout');
  },

  me: (): Promise<UserResponse> => getData<UserResponse>({ method: 'GET', url: '/v1/auth/me' }),
};
