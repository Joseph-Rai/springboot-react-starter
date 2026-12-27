package com.example.starter.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * SPA(BrowserRouter) 새로고침/직접 진입 대응 인터셉터.
 *
 * <p>단일 서버 배포에서는 서버가 index.html 하나만 내려주고 화면 전환은 React Router 가 담당한다.
 * 그래서 브라우저에서 {@code /samples} 같은 경로로 바로 들어오거나 F5 로 새로고침하면,
 * 서버에는 해당 정적 파일이 없어 404 가 나버린다. 이 인터셉터가 그런 GET 요청을
 * 내부 포워드({@code forward:/index.html})로 index.html 에 넘겨준다.
 *
 * <p>제외 대상:
 * <ul>
 *   <li>{@code /api}, {@code /swagger-ui}, {@code /v3/api-docs}, {@code /actuator}, {@code /error}</li>
 *   <li>정적 파일 확장자(.js, .css, .png, .svg, .ico, .json, .woff2, .html 등)</li>
 *   <li>GET 이외의 메서드(POST/PUT/DELETE 등)</li>
 * </ul>
 *
 * <p>redirect 대신 forward 를 쓰는 이유: 브라우저 URL 을 유지하고 한 번의 응답(200)으로 끝나기 때문.
 */
@Component
public class SpaRoutingInterceptor implements HandlerInterceptor {

    private static final String INDEX_HTML = "/index.html";

    /** 백엔드 API/문서 경로는 SPA 라우팅 대상에서 제외한다. */
    private static final List<String> EXCLUDED_PREFIXES = List.of(
            "/api",
            "/swagger-ui",
            "/v3/api-docs",
            "/actuator",
            "/error"
    );

    /**
     * 정적 파일 확장자 목록.
     * index.html 의 "html" 도 포함되어 있어, forward 된 요청이 다시 인터셉터를 타도 무한 포워딩이 되지 않는다.
     */
    private static final Set<String> STATIC_EXTENSIONS = Set.of(
            "html", "htm",
            "js", "mjs", "cjs", "map",
            "css",
            "png", "jpg", "jpeg", "gif", "svg", "ico", "webp", "avif",
            "json", "xml", "txt", "webmanifest",
            "woff", "woff2", "ttf", "otf", "eot",
            "wasm", "pdf"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (isExcluded(path) || hasStaticExtension(path)) {
            return true;
        }

        // 브라우저 URL 은 그대로 두고 내부 포워드로 index.html 을 응답한다.
        request.getRequestDispatcher(INDEX_HTML).forward(request, response);
        return false;
    }

    private boolean isExcluded(String path) {
        return EXCLUDED_PREFIXES.stream()
                .anyMatch(prefix -> path.equals(prefix) || path.startsWith(prefix + "/"));
    }

    private boolean hasStaticExtension(String path) {
        int lastSlash = path.lastIndexOf('/');
        String fileName = path.substring(lastSlash + 1);
        int dot = fileName.lastIndexOf('.');
        if (dot < 0) {
            return false;
        }
        String extension = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        return STATIC_EXTENSIONS.contains(extension);
    }
}
