package com.example.starter.domain.sample;

import com.example.starter.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/**
 * 샘플 도메인 엔티티 — {@link BaseEntity} 상속 + Soft Delete.
 *
 * <p>Soft Delete 설계:
 * <ul>
 *   <li>{@code @SQLRestriction("DEL_YN = 'N'")} — 모든 SELECT 에 "삭제되지 않은 행" 조건을 자동으로 붙인다.
 *       Hibernate 6.3 부터 기존 {@code @Where} 는 deprecated 되고 {@code @SQLRestriction} 으로 대체되었다.</li>
 *   <li>{@code @SQLDelete} — {@code repository.delete(entity)} 호출 시 실제 DELETE 대신
 *       {@code UPDATE ... SET DEL_YN = 'Y'} 를 실행한다.</li>
 * </ul>
 *
 * <p>주의:
 * <ul>
 *   <li>{@code @SQLRestriction} 은 native query 에는 적용되지 않는다. 삭제된 행까지 조회해야 할 때는
 *       native query 또는 별도 QueryDSL/JdbcTemplate 쿼리를 사용한다.</li>
 *   <li>{@code @SQLDelete} 는 Hibernate 가 만든 UPDATE 문이므로 수정자(LAST_USER_ID) 와 수정일시
 *       갱신이 필요하면 문장에 포함하거나 Soft Delete 메서드({@code BaseEntity.softDelete()}) + JPA 변경 감지를 쓴다.</li>
 * </ul>
 */
@Entity
@Table(name = "SAMPLE")
@SQLRestriction("DEL_YN = 'N'")
@SQLDelete(sql = "UPDATE SAMPLE SET DEL_YN = 'Y', TIME_STAMP = CURRENT_TIMESTAMP WHERE ID = ?")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Sample extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;

    @Column(name = "CONTENT", length = 2000)
    private String content;

    public Sample(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }
}
