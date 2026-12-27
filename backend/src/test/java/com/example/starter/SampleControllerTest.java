package com.example.starter;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.starter.common.exception.BusinessException;
import com.example.starter.common.exception.ErrorCode;
import com.example.starter.common.exception.GlobalExceptionHandler;
import com.example.starter.domain.sample.SampleController;
import com.example.starter.domain.sample.SampleService;
import com.example.starter.domain.sample.dto.CursorPageResponse;
import com.example.starter.domain.sample.dto.SampleCreateRequest;
import com.example.starter.domain.sample.dto.SampleResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * 컨트롤러 테스트 — {@code @WebMvcTest} 대신 {@code MockMvcBuilders.standaloneSetup} 사용.
 *
 * <p>왜 standaloneSetup 인가?
 * <ul>
 *   <li>Spring 컨텍스트(슬라이스)를 띄우지 않아 테스트가 빠르고, 필요한 컨트롤러/어드바이스만 명시적으로 등록된다.</li>
 *   <li>스프링 시큐리티 필터, JPA Auditing, DataSource 등 무관한 설정이 테스트에 끌려 들어오지 않는다.</li>
 *   <li>컨트롤러의 의존성은 mock() 으로 갈아끼워 HTTP 계층(매핑·검증·직렬화·상태코드)만 검증한다.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
class SampleControllerTest {

    @Mock
    private SampleService sampleService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SampleController(sampleService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/samples — 커서 페이지 응답을 공통 래퍼로 감싸 반환한다")
    void getSamples_returnsCursorPage() throws Exception {
        LocalDateTime now = LocalDateTime.of(2026, 1, 1, 12, 0);
        SampleResponse sample = new SampleResponse(2L, "제목", "내용", now, now);
        CursorPageResponse<SampleResponse> page = new CursorPageResponse<>(List.of(sample), 2L, true, 20);

        when(sampleService.getSamples(null, 20)).thenReturn(page);

        mockMvc.perform(get("/api/v1/samples"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].id").value(2))
                .andExpect(jsonPath("$.data.content[0].title").value("제목"))
                .andExpect(jsonPath("$.data.nextCursor").value(2))
                .andExpect(jsonPath("$.data.hasNext").value(true));
    }

    @Test
    @DisplayName("POST /api/v1/samples — 생성 요청은 201과 생성 결과를 반환한다")
    void createSample_returnsCreated() throws Exception {
        LocalDateTime now = LocalDateTime.of(2026, 1, 1, 12, 0);
        SampleResponse response = new SampleResponse(10L, "새 샘플", "내용", now, now);

        when(sampleService.createSample(any(SampleCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/samples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"새 샘플","content":"내용"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(10))
                .andExpect(jsonPath("$.data.title").value("새 샘플"));

        verify(sampleService).createSample(any(SampleCreateRequest.class));
    }

    @Test
    @DisplayName("POST /api/v1/samples — 제목이 비어 있으면 400과 INVALID_INPUT 공통 응답을 반환한다")
    void createSample_validationFail() throws Exception {
        mockMvc.perform(post("/api/v1/samples")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","content":"내용"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("COMMON_400"))
                .andExpect(jsonPath("$.message").value(containsString("title")));
    }

    @Test
    @DisplayName("GET /api/v1/samples/{id} — 없는 리소스면 404 공통 응답을 반환한다")
    void getSample_notFound() throws Exception {
        when(sampleService.getSample(999L))
                .thenThrow(new BusinessException(ErrorCode.NOT_FOUND, "샘플을 찾을 수 없습니다. id=999"));

        mockMvc.perform(get("/api/v1/samples/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("COMMON_404"))
                .andExpect(jsonPath("$.message").value(containsString("999")));
    }

    @Test
    @DisplayName("DELETE /api/v1/samples/{id} — 서비스에 삭제를 위임하고 200을 반환한다")
    void deleteSample_delegatesToService() throws Exception {
        mockMvc.perform(delete("/api/v1/samples/{id}", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(sampleService).deleteSample(7L);
    }
}
