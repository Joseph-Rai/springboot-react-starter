import type { SampleListParams } from '../api/samples';

const AUTH = 'auth' as const;
const SAMPLES = 'samples' as const;

/**
 * TanStack Query 키 모음 — 무효화(invalidateQueries) 범위를 한 곳에서 관리한다.
 * 예) queryClient.invalidateQueries({ queryKey: queryKeys.samples.all }) → 목록/상세 쿼리가 모두 무효화된다.
 */
export const queryKeys = {
  auth: {
    all: [AUTH] as const,
    me: () => [AUTH, 'me'] as const,
  },
  samples: {
    all: [SAMPLES] as const,
    lists: () => [SAMPLES, 'list'] as const,
    list: (params: SampleListParams) => [SAMPLES, 'list', params] as const,
    detail: (id: number) => [SAMPLES, 'detail', id] as const,
  },
};
