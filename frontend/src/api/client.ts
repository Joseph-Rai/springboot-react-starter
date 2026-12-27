import axios, { AxiosError, type AxiosRequestConfig } from 'axios';

/** 백엔드 공통 응답 래퍼(com.example.starter.common.response.ApiResponse)와 모양을 맞춘다. */
export interface ApiResponse<T> {
  success: boolean;
  data: T;
  message: string;
  code: string | null;
  timestamp: string;
}

export class ApiError extends Error {
  readonly status?: number;
  readonly code?: string | null;

  constructor(message: string, status?: number, code?: string | null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
  }
}

const client = axios.create({
  baseURL: '/api',
  withCredentials: true, // HttpSession(JSESSIONID) 쿠키를 함께 보낸다.
  timeout: 10_000,
  headers: { 'Content-Type': 'application/json' },
});

// 요청 인터셉터 — JWT 등 토큰 기반 인증으로 전환할 때 Authorization 헤더를 여기에서 붙인다.
client.interceptors.request.use((config) => {
  const accessToken = localStorage.getItem('accessToken');
  if (accessToken) {
    config.headers.Authorization = `Bearer ${accessToken}`;
  }
  return config;
});

// 응답 인터셉터 — 401 이면 로그인 페이지로 보내고, 모든 에러를 ApiError 로 정규화한다.
client.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiResponse<unknown>>) => {
    const status = error.response?.status;
    const isLoginRequest = error.config?.url?.includes('/v1/auth/login') ?? false;

    if (status === 401 && !isLoginRequest) {
      // 세션 만료/미인증. 무한 리다이렉트를 막기 위해 이미 로그인 페이지면 이동하지 않는다.
      if (window.location.pathname !== '/login') {
        window.location.assign('/login');
      }
    }

    const serverMessage = error.response?.data?.message;
    const message =
      serverMessage ??
      (error.code === 'ECONNABORTED'
        ? '요청 시간이 초과되었습니다.'
        : error.message || '알 수 없는 오류가 발생했습니다.');

    return Promise.reject(new ApiError(message, status, error.response?.data?.code ?? null));
  },
);

/** ApiResponse 래퍼를 풀어서 data 만 돌려주는 헬퍼 */
export async function getData<T>(config: AxiosRequestConfig): Promise<T> {
  const { data } = await client.request<ApiResponse<T>>(config);
  return data.data;
}

export default client;
