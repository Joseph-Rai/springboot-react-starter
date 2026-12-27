import client, { getData, type ApiResponse } from './client';

export interface Sample {
  id: number;
  title: string;
  content: string | null;
  inputDt: string;
  timeStamp: string;
}

export interface SampleListParams {
  cursor?: number;
  size?: number;
}

export interface SampleCreateRequest {
  title: string;
  content?: string;
}

export interface SampleUpdateRequest {
  title: string;
  content?: string;
}

export interface CursorPageResponse<T> {
  content: T[];
  nextCursor: number | null;
  hasNext: boolean;
  size: number;
}

export const sampleApi = {
  list: (params: SampleListParams = {}): Promise<CursorPageResponse<Sample>> =>
    getData<CursorPageResponse<Sample>>({
      method: 'GET',
      url: '/v1/samples',
      params: { cursor: params.cursor, size: params.size ?? 20 },
    }),

  detail: (id: number): Promise<Sample> =>
    getData<Sample>({ method: 'GET', url: `/v1/samples/${id}` }),

  create: async (payload: SampleCreateRequest): Promise<Sample> => {
    const { data } = await client.post<ApiResponse<Sample>>('/v1/samples', payload);
    return data.data;
  },

  update: async (id: number, payload: SampleUpdateRequest): Promise<Sample> => {
    const { data } = await client.put<ApiResponse<Sample>>(`/v1/samples/${id}`, payload);
    return data.data;
  },

  remove: async (id: number): Promise<void> => {
    await client.delete<ApiResponse<void>>(`/v1/samples/${id}`);
  },
};
