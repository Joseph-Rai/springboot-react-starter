import { Navigate, Outlet, useLocation } from 'react-router-dom';
import type { UserResponse } from '../api/auth';
import { useMe } from '../hooks/useAuth';

/** AuthLayout 이 하위 라우트로 내려주는 outlet context */
export interface AuthOutletContext {
  user: UserResponse;
}

/**
 * 인증 가드 레이아웃.
 * - 인증 확인 중: 로딩 화면
 * - 미인증(401/에러): /login 으로 리다이렉트 (원래 경로를 state.from 에 남겨 로그인 후 복귀시킨다)
 * - 인증됨: 하위 라우트를 <Outlet context={{ user }} /> 로 렌더링
 */
export default function AuthLayout() {
  const location = useLocation();
  const { data: user, isLoading, isError } = useMe();

  if (isLoading) {
    return (
      <div className="auth-loading" role="status">
        인증 정보를 확인하는 중...
      </div>
    );
  }

  if (isError || !user) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }

  return <Outlet context={{ user } satisfies AuthOutletContext} />;
}
