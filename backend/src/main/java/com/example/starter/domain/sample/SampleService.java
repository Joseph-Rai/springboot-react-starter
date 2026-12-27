package com.example.starter.domain.sample;

import com.example.starter.common.exception.BusinessException;
import com.example.starter.common.exception.ErrorCode;
import com.example.starter.domain.sample.dto.CursorPageResponse;
import com.example.starter.domain.sample.dto.SampleCreateRequest;
import com.example.starter.domain.sample.dto.SampleResponse;
import com.example.starter.domain.sample.dto.SampleUpdateRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SampleService {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final SampleRepository sampleRepository;

    /**
     * 커서 기반 목록 조회.
     *
     * <p>hasNext 판별을 위해 size + 1 건을 조회한 뒤, 초과분이 있으면 마지막 1건을 잘라낸다.
     */
    public CursorPageResponse<SampleResponse> getSamples(Long cursor, Integer size) {
        int pageSize = normalizeSize(size);
        PageRequest pageable = PageRequest.of(0, pageSize + 1);

        List<Sample> rows = (cursor == null)
                ? sampleRepository.findByOrderByIdDesc(pageable)
                : sampleRepository.findByIdLessThanOrderByIdDesc(cursor, pageable);

        boolean hasNext = rows.size() > pageSize;
        List<Sample> page = hasNext ? rows.subList(0, pageSize) : rows;
        Long nextCursor = page.isEmpty() ? null : page.get(page.size() - 1).getId();

        return new CursorPageResponse<>(
                page.stream().map(SampleResponse::from).toList(),
                nextCursor,
                hasNext,
                pageSize
        );
    }

    public SampleResponse getSample(Long id) {
        return SampleResponse.from(findSample(id));
    }

    @Transactional
    public SampleResponse createSample(SampleCreateRequest request) {
        Sample saved = sampleRepository.save(new Sample(request.title(), request.content()));
        return SampleResponse.from(saved);
    }

    @Transactional
    public SampleResponse updateSample(Long id, SampleUpdateRequest request) {
        // JPA 변경 감지(dirty checking)로 UPDATE 가 나간다.
        Sample sample = findSample(id);
        sample.update(request.title(), request.content());
        // 응답에 갱신된 감사 컬럼(TIME_STAMP 등 @PreUpdate 값)을 반영하기 위해 즉시 flush 한다.
        sampleRepository.flush();
        return SampleResponse.from(sample);
    }

    @Transactional
    public void deleteSample(Long id) {
        // @SQLDelete 로 인해 실제 DELETE 대신 UPDATE(DEL_YN = 'Y') 가 실행된다.
        sampleRepository.delete(findSample(id));
    }

    private Sample findSample(Long id) {
        return sampleRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "샘플을 찾을 수 없습니다. id=" + id));
    }

    private int normalizeSize(Integer size) {
        if (size == null || size < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }
}
