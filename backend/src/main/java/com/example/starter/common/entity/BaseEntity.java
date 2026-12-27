package com.example.starter.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import lombok.Getter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * 공통 감사(Audit) 컬럼 6종을 가진 엔티티 상위 클래스.
 *
 * <pre>
 *  INPUT_DT       등록일시   (@CreatedDate)
 *  INPUT_USER_ID  등록자 ID  (@CreatedBy)
 *  TIME_STAMP     수정일시   (@LastModifiedDate)
 *  LAST_USER_ID   수정자 ID  (@LastModifiedBy)
 *  DEL_YN         삭제 여부  (Y/N, Soft Delete 플래그)
 *  COMMENTS       비고
 * </pre>
 *
 * <p>감사 컬럼 값은 {@code @EntityListeners(AuditingEntityListener.class)} 와
 * {@code JpaAuditConfig}의 {@code @EnableJpaAuditing} + {@code AuditorAware} 로 자동 채워진다.
 *
 * <p>삭제는 행을 실제로 지우지 않고 {@code DEL_YN = 'Y'} 로 표시하는 Soft Delete 를 사용한다.
 * 조회 시 자동 제외는 각 엔티티의 {@code @SQLRestriction("DEL_YN = 'N'")} 이 담당한다.
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    public static final String DEL_YN_N = "N";
    public static final String DEL_YN_Y = "Y";

    /** 등록일시 (INSERT 시 자동, 이후 변경 불가) */
    @CreatedDate
    @Column(name = "INPUT_DT", nullable = false, updatable = false)
    private LocalDateTime inputDt;

    /** 등록자 ID */
    @CreatedBy
    @Column(name = "INPUT_USER_ID", nullable = false, updatable = false, length = 50)
    private String inputUserId;

    /** 수정일시 (INSERT/UPDATE 시 자동) */
    @LastModifiedDate
    @Column(name = "TIME_STAMP", nullable = false)
    private LocalDateTime timeStamp;

    /** 수정자 ID */
    @LastModifiedBy
    @Column(name = "LAST_USER_ID", nullable = false, length = 50)
    private String lastUserId;

    /** 삭제 여부 (N: 정상, Y: 삭제됨) */
    @Column(name = "DEL_YN", nullable = false, length = 1)
    private String delYn = DEL_YN_N;

    /** 비고 */
    @Column(name = "COMMENTS", length = 500)
    private String comments;

    /** Soft Delete: 행을 지우지 않고 삭제 플래그만 세운다. */
    public void softDelete() {
        this.delYn = DEL_YN_Y;
    }

    /** Soft Delete 복구 */
    public void restore() {
        this.delYn = DEL_YN_N;
    }

    public boolean isDeleted() {
        return DEL_YN_Y.equals(this.delYn);
    }

    public void updateComments(String comments) {
        this.comments = comments;
    }
}
