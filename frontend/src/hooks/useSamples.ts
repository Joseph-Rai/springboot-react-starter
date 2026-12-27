import { useInfiniteQuery, useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  sampleApi,
  type SampleCreateRequest,
  type SampleUpdateRequest,
} from '../api/samples';
import { queryKeys } from './queryKeys';

const DEFAULT_PAGE_SIZE = 20;

/**
 * 커서 기반 목록 — useInfiniteQuery 의 pageParam 을 그대로 API 의 cursor 로 넘긴다.
 * "더 보기" 버튼에서 fetchNextPage() 를 호출하면 다음 커서로 이어서 불러온다.
 */
export function useSamples(size: number = DEFAULT_PAGE_SIZE) {
  return useInfiniteQuery({
    queryKey: queryKeys.samples.list({ size }),
    queryFn: ({ pageParam }) => sampleApi.list({ cursor: pageParam, size }),
    initialPageParam: undefined as number | undefined,
    getNextPageParam: (lastPage) =>
      lastPage.hasNext && lastPage.nextCursor != null ? lastPage.nextCursor : undefined,
  });
}

/** 샘플 단건 조회 (id 가 null 이면 비활성) */
export function useSample(id: number | null) {
  return useQuery({
    queryKey: queryKeys.samples.detail(id ?? 0),
    queryFn: () => sampleApi.detail(id as number),
    enabled: id != null,
  });
}

/** 샘플 생성 mutation — 성공 시 샘플 관련 쿼리 전체를 무효화한다. */
export function useCreateSample() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (payload: SampleCreateRequest) => sampleApi.create(payload),
    onSuccess: () => {
      return queryClient.invalidateQueries({ queryKey: queryKeys.samples.all });
    },
  });
}

/** 샘플 수정 mutation — 목록과 해당 상세 쿼리를 무효화한다. */
export function useUpdateSample() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, payload }: { id: number; payload: SampleUpdateRequest }) =>
      sampleApi.update(id, payload),
    onSuccess: (_updated, variables) => {
      queryClient.invalidateQueries({ queryKey: queryKeys.samples.lists() });
      queryClient.invalidateQueries({ queryKey: queryKeys.samples.detail(variables.id) });
    },
  });
}

/** 샘플 삭제 mutation (Soft Delete) — 성공 시 샘플 관련 쿼리 전체를 무효화한다. */
export function useDeleteSample() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => sampleApi.remove(id),
    onSuccess: () => {
      return queryClient.invalidateQueries({ queryKey: queryKeys.samples.all });
    },
  });
}
