import { useState, type FormEvent } from 'react';
import { useNavigate, useOutletContext } from 'react-router-dom';
import { ApiError } from '../api/client';
import { useLogout } from '../hooks/useAuth';
import {
  useCreateSample,
  useDeleteSample,
  useSamples,
  useUpdateSample,
} from '../hooks/useSamples';
import type { AuthOutletContext } from '../layouts/AuthLayout';

export default function SamplePage() {
  const { user } = useOutletContext<AuthOutletContext>();
  const navigate = useNavigate();

  const logout = useLogout();
  const samples = useSamples();
  const createSample = useCreateSample();
  const updateSample = useUpdateSample();
  const deleteSample = useDeleteSample();

  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [editingId, setEditingId] = useState<number | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const items = samples.data?.pages.flatMap((page) => page.content) ?? [];
  const isMutating = createSample.isPending || updateSample.isPending;

  const handleError = (error: unknown) => {
    setErrorMessage(error instanceof ApiError ? error.message : '요청을 처리하지 못했습니다.');
  };

  const resetForm = () => {
    setTitle('');
    setContent('');
    setEditingId(null);
    setErrorMessage(null);
  };

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setErrorMessage(null);

    const payload = { title: title.trim(), content: content.trim() || undefined };

    if (editingId == null) {
      createSample.mutate(payload, { onSuccess: resetForm, onError: handleError });
    } else {
      updateSample.mutate({ id: editingId, payload }, { onSuccess: resetForm, onError: handleError });
    }
  };

  const handleEdit = (id: number, nextTitle: string, nextContent: string | null) => {
    setEditingId(id);
    setTitle(nextTitle);
    setContent(nextContent ?? '');
    setErrorMessage(null);
  };

  const handleDelete = (id: number) => {
    if (!window.confirm('삭제하시겠습니까? (Soft Delete — DEL_YN = Y)')) {
      return;
    }
    deleteSample.mutate(id, { onError: handleError });
  };

  const handleLogout = () => {
    logout.mutate(undefined, {
      onSettled: () => navigate('/login', { replace: true }),
    });
  };

  return (
    <div className="app-shell">
      <header className="topbar">
        <h1>Spring Boot + React Starter</h1>
        <div className="topbar-user">
          <span>
            {user.name} ({user.username})
          </span>
          <button
            type="button"
            className="secondary"
            onClick={handleLogout}
            disabled={logout.isPending}
          >
            로그아웃
          </button>
        </div>
      </header>

      <main className="content">
        <section className="card">
          <h2>{editingId == null ? '샘플 생성' : `샘플 수정 #${editingId}`}</h2>
          <form className="sample-form" onSubmit={handleSubmit}>
            <input
              placeholder="제목"
              value={title}
              maxLength={200}
              onChange={(event) => setTitle(event.target.value)}
              required
            />
            <textarea
              placeholder="내용"
              value={content}
              maxLength={2000}
              rows={3}
              onChange={(event) => setContent(event.target.value)}
            />
            <div className="form-actions">
              <button type="submit" disabled={isMutating}>
                {editingId == null ? '등록' : '수정'}
              </button>
              {editingId != null && (
                <button type="button" className="secondary" onClick={resetForm}>
                  취소
                </button>
              )}
            </div>
          </form>
          {errorMessage && (
            <p className="error" role="alert">
              {errorMessage}
            </p>
          )}
        </section>

        <section className="card">
          <h2>샘플 목록</h2>
          {samples.isLoading ? (
            <p className="muted">불러오는 중...</p>
          ) : samples.isError ? (
            <p className="error">목록을 불러오지 못했습니다.</p>
          ) : items.length === 0 ? (
            <p className="muted">등록된 샘플이 없습니다.</p>
          ) : (
            <ul className="sample-list">
              {items.map((sample) => (
                <li key={sample.id}>
                  <div>
                    <strong>{sample.title}</strong>
                    {sample.content && <p>{sample.content}</p>}
                    <small className="muted">
                      #{sample.id} · {new Date(sample.inputDt).toLocaleString('ko-KR')}
                    </small>
                  </div>
                  <div className="row-actions">
                    <button
                      type="button"
                      className="secondary"
                      onClick={() => handleEdit(sample.id, sample.title, sample.content)}
                    >
                      수정
                    </button>
                    <button
                      type="button"
                      className="danger"
                      onClick={() => handleDelete(sample.id)}
                      disabled={deleteSample.isPending}
                    >
                      삭제
                    </button>
                  </div>
                </li>
              ))}
            </ul>
          )}

          {samples.hasNextPage && (
            <button
              type="button"
              className="load-more"
              onClick={() => samples.fetchNextPage()}
              disabled={samples.isFetchingNextPage}
            >
              {samples.isFetchingNextPage ? '불러오는 중...' : '더 보기'}
            </button>
          )}
        </section>
      </main>
    </div>
  );
}
