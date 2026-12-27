package com.example.starter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.starter.common.exception.BusinessException;
import com.example.starter.common.exception.ErrorCode;
import com.example.starter.domain.sample.Sample;
import com.example.starter.domain.sample.SampleRepository;
import com.example.starter.domain.sample.SampleService;
import com.example.starter.domain.sample.dto.CursorPageResponse;
import com.example.starter.domain.sample.dto.SampleCreateRequest;
import com.example.starter.domain.sample.dto.SampleResponse;
import com.example.starter.domain.sample.dto.SampleUpdateRequest;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 서비스 단위 테스트 — Spring 컨텍스트 없이 {@code mock()} + {@code new} 생성자 주입으로 의존성을 갈아끼운다.
 *
 * <p>서비스의 비즈니스 규칙(커서 계산, 정규화, 예외)만 빠르게 검증한다.
 */
class SampleServiceTest {

    private SampleRepository sampleRepository;
    private SampleService sampleService;

    @BeforeEach
    void setUp() {
        sampleRepository = mock(SampleRepository.class);
        sampleService = new SampleService(sampleRepository);
    }

    @Test
    @DisplayName("getSamples — 첫 페이지: size+1 건을 조회해 hasNext 와 nextCursor 를 계산한다")
    void getSamples_firstPage() {
        Sample s3 = sampleWithId(3L, "셋");
        Sample s2 = sampleWithId(2L, "둘");
        Sample s1 = sampleWithId(1L, "하나");

        when(sampleRepository.findByOrderByIdDesc(argThat((Pageable p) -> p.getPageSize() == 3)))
                .thenReturn(List.of(s3, s2, s1));

        CursorPageResponse<SampleResponse> result = sampleService.getSamples(null, 2);

        assertThat(result.size()).isEqualTo(2);
        assertThat(result.content()).extracting(SampleResponse::id).containsExactly(3L, 2L);
        assertThat(result.nextCursor()).isEqualTo(2L);
        assertThat(result.hasNext()).isTrue();
    }

    @Test
    @DisplayName("getSamples — 커서가 있으면 커서 미만 조회를 사용하고, 남은 데이터가 없으면 hasNext=false")
    void getSamples_withCursor() {
        Sample s1 = sampleWithId(1L, "하나");

        when(sampleRepository.findByIdLessThanOrderByIdDesc(eq(2L), any(Pageable.class)))
                .thenReturn(List.of(s1));

        CursorPageResponse<SampleResponse> result = sampleService.getSamples(2L, 2);

        assertThat(result.content()).extracting(SampleResponse::id).containsExactly(1L);
        assertThat(result.hasNext()).isFalse();
        assertThat(result.nextCursor()).isEqualTo(1L);
        verify(sampleRepository, never()).findByOrderByIdDesc(any(Pageable.class));
    }

    @Test
    @DisplayName("getSamples — 페이지 크기는 1~100 으로 정규화된다")
    void getSamples_normalizesSize() {
        when(sampleRepository.findByOrderByIdDesc(any(Pageable.class))).thenReturn(List.of());

        CursorPageResponse<SampleResponse> tooLarge = sampleService.getSamples(null, 500);
        CursorPageResponse<SampleResponse> tooSmall = sampleService.getSamples(null, 0);

        assertThat(tooLarge.size()).isEqualTo(100);
        assertThat(tooSmall.size()).isEqualTo(20);
        assertThat(tooLarge.content()).isEmpty();
        assertThat(tooLarge.nextCursor()).isNull();
    }

    @Test
    @DisplayName("createSample — 저장된 엔티티를 응답 DTO 로 변환한다")
    void createSample() {
        when(sampleRepository.save(any(Sample.class))).thenAnswer(invocation -> {
            Sample entity = invocation.getArgument(0);
            ReflectionTestUtils.setField(entity, "id", 1L);
            return entity;
        });

        SampleResponse response = sampleService.createSample(new SampleCreateRequest("새 제목", "새 내용"));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("새 제목");
        assertThat(response.content()).isEqualTo("새 내용");
    }

    @Test
    @DisplayName("updateSample — 엔티티 필드를 바꾸고(변경 감지) 결과를 반환한다")
    void updateSample() {
        Sample sample = sampleWithId(5L, "이전 제목");
        when(sampleRepository.findById(5L)).thenReturn(Optional.of(sample));

        SampleResponse response = sampleService.updateSample(5L, new SampleUpdateRequest("새 제목", "새 내용"));

        assertThat(sample.getTitle()).isEqualTo("새 제목");
        assertThat(sample.getContent()).isEqualTo("새 내용");
        assertThat(response.title()).isEqualTo("새 제목");
    }

    @Test
    @DisplayName("deleteSample — 없는 ID 면 NOT_FOUND 예외를 던지고 delete 를 호출하지 않는다")
    void deleteSample_notFound() {
        when(sampleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sampleService.deleteSample(99L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);

        verify(sampleRepository, never()).delete(any(Sample.class));
    }

    @Test
    @DisplayName("deleteSample — 존재하면 repository.delete 에 위임한다 (@SQLDelete 로 Soft Delete)")
    void deleteSample_delegatesToRepository() {
        Sample sample = sampleWithId(7L, "삭제 대상");
        when(sampleRepository.findById(7L)).thenReturn(Optional.of(sample));

        sampleService.deleteSample(7L);

        verify(sampleRepository).delete(sample);
    }

    private Sample sampleWithId(Long id, String title) {
        Sample sample = new Sample(title, "내용");
        ReflectionTestUtils.setField(sample, "id", id);
        return sample;
    }
}
