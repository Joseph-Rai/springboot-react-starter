package com.example.starter.domain.sample;

import com.example.starter.common.response.ApiResponse;
import com.example.starter.domain.sample.dto.CursorPageResponse;
import com.example.starter.domain.sample.dto.SampleCreateRequest;
import com.example.starter.domain.sample.dto.SampleResponse;
import com.example.starter.domain.sample.dto.SampleUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Sample", description = "샘플 CRUD + 커서 페이지네이션")
@RestController
@RequestMapping("/api/v1/samples")
@RequiredArgsConstructor
public class SampleController {

    private final SampleService sampleService;

    @Operation(summary = "샘플 목록 (커서 페이지네이션)")
    @GetMapping
    public ApiResponse<CursorPageResponse<SampleResponse>> getSamples(
            @Parameter(description = "이전 응답의 nextCursor. 첫 페이지는 생략")
            @RequestParam(required = false) Long cursor,
            @Parameter(description = "페이지 크기 (기본 20, 최대 100)")
            @RequestParam(required = false, defaultValue = "20") Integer size) {
        return ApiResponse.ok(sampleService.getSamples(cursor, size));
    }

    @Operation(summary = "샘플 단건 조회")
    @GetMapping("/{id}")
    public ApiResponse<SampleResponse> getSample(@PathVariable Long id) {
        return ApiResponse.ok(sampleService.getSample(id));
    }

    @Operation(summary = "샘플 생성")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<SampleResponse> createSample(@Valid @RequestBody SampleCreateRequest request) {
        return ApiResponse.ok(sampleService.createSample(request));
    }

    @Operation(summary = "샘플 수정")
    @PutMapping("/{id}")
    public ApiResponse<SampleResponse> updateSample(@PathVariable Long id,
                                                    @Valid @RequestBody SampleUpdateRequest request) {
        return ApiResponse.ok(sampleService.updateSample(id, request));
    }

    @Operation(summary = "샘플 삭제 (Soft Delete)")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteSample(@PathVariable Long id) {
        sampleService.deleteSample(id);
        return ApiResponse.ok();
    }
}
