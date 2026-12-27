package com.example.starter.domain.sample;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Sample Repository.
 *
 * <p>{@link Sample} 에 걸린 {@code @SQLRestriction("DEL_YN = 'N'")} 덕분에 아래 파생 쿼리에도
 * "삭제되지 않은 행" 조건이 자동으로 추가된다.
 */
public interface SampleRepository extends JpaRepository<Sample, Long> {

    /** 첫 페이지: ID 내림차순으로 조회한다. */
    List<Sample> findByOrderByIdDesc(Pageable pageable);

    /** 다음 페이지: 직전 페이지 마지막 ID(cursor) 보다 작은 항목을 ID 내림차순으로 조회한다. */
    List<Sample> findByIdLessThanOrderByIdDesc(Long id, Pageable pageable);
}
