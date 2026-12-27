import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { authApi, type LoginRequest } from '../api/auth';
import { queryKeys } from './queryKeys';

/** 현재 로그인 사용자 조회. 401 이면 에러 상태가 되고 AuthLayout 이 /login 으로 보낸다. */
export function useMe() {
  return useQuery({
    queryKey: queryKeys.auth.me(),
    queryFn: authApi.me,
    retry: false,
    staleTime: 5 * 60 * 1000,
  });
}

/** 로그인 mutation — 성공 시 me 쿼리 캐시를 로그인 사용자로 즉시 채운다. */
export function useLogin() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (payload: LoginRequest) => authApi.login(payload),
    onSuccess: (user) => {
      queryClient.setQueryData(queryKeys.auth.me(), user);
    },
  });
}

/** 로그아웃 mutation — 성공 시 모든 쿼리 캐시를 비운다. */
export function useLogout() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => authApi.logout(),
    onSuccess: () => {
      queryClient.clear();
    },
  });
}
