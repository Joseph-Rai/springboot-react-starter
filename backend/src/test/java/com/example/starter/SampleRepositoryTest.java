package com.example.starter;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.starter.config.JpaAuditConfig;
import com.example.starter.domain.sample.Sample;
import com.example.starter.domain.sample.SampleRepository;
import jakarta.persistence.EntityManager;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Repository 슬라이스 테스트 — {@code @DataJpaTest} + 인메모리 H2.
 *
 * <p>{@code @DataJpaTest} 는 엔티티와 Repository 만 스캔하고 일반 {@code @Configuration} 은 자동으로
 * 로드하지 않는다. 그래서 감사 컬럼(@CreatedBy 등)이 채워지도록 {@link JpaAuditConfig} 를 {@code @Import} 했다.
 *
 * <pre>
 * [멀티 DataSource 확장 팁 — 커스텀 테스트 애노테이션]
 * 이 프로젝트는 Primary/Secondary 두 개의 DataSource 를 가진다. 위 테스트는 Primary(H2)만 검증한다.
 * Secondary 쪽 Repository 도 같은 방식으로 테스트해야 하면 아래처럼 조합 애노테이션을 하나 만들어 재사용한다.
 *
 *   &#64;Target(ElementType.TYPE)
 *   &#64;Retention(RetentionPolicy.RUNTIME)
 *   &#64;DataJpaTest(showSql = false)
 *   &#64;ActiveProfiles("test")
 *   &#64;AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
 *   &#64;Import({ SecondaryDataSourceConfig.class, SecondaryJpaConfig.class, SecondaryAuditConfig.class })
 *   &#64;interface SecondaryDataJpaTest { }
 *
 * 이후 테스트 클래스에는 {@code @SecondaryDataJpaTest} 만 붙이면 된다.
 * (DataSource/JPA 설정 클래스를 별도로 띄우는 경우 반드시 @Import 로 명시해야 슬라이스에 포함된다.)
 * </pre>
 */
@DataJpaTest
@ActiveProfiles("test")
@Import(JpaAuditConfig.class)
class SampleRepositoryTest {

    @Autowired
    private SampleRepository sampleRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("저장 시 BaseEntity 감사 컬럼 6종 중 자동 컬럼이 채워진다")
    void save_fillsAuditColumns() {
        Sample saved = sampleRepository.saveAndFlush(new Sample("감사 테스트", "내용"));

        assertThat(saved.getInputDt()).isNotNull();
        assertThat(saved.getTimeStamp()).isNotNull();
        assertThat(saved.getInputUserId()).isEqualTo("system");
        assertThat(saved.getLastUserId()).isEqualTo("system");
        assertThat(saved.getDelYn()).isEqualTo("N");
    }

    @Test
    @DisplayName("delete() 는 실제 DELETE 대신 Soft Delete(UPDATE DEL_YN='Y') 를 실행하고, 조회에서 숨긴다")
    void delete_softDeletesAndHidesFromSelect() {
        Sample saved = sampleRepository.saveAndFlush(new Sample("삭제 테스트", "내용"));
        Long id = saved.getId();

        sampleRepository.delete(saved);
        entityManager.flush();
        entityManager.clear();

        // @SQLRestriction("DEL_YN = 'N'") 덕분에 findById/findAll 에서 보이지 않는다.
        assertThat(sampleRepository.findById(id)).isEmpty();
        assertThat(sampleRepository.findAll()).isEmpty();

        // 행 자체는 남아 있고 DEL_YN 만 'Y' 로 바뀌었는지 native query 로 확인한다.
        Object delYn = entityManager.createNativeQuery("SELECT DEL_YN FROM SAMPLE WHERE ID = :id")
                .setParameter("id", id)
                .getSingleResult();
        // H2 는 CHAR(1) 컬럼을 Character 로 돌려주므로 toString() 으로 비교한다.
        assertThat(delYn.toString()).isEqualTo("Y");
    }

    @Test
    @DisplayName("커서 페이지 쿼리는 ID 내림차순으로 조회하고 커서보다 작은 항목만 반환한다")
    void cursorQueries_orderByIdDesc() {
        Sample first = sampleRepository.saveAndFlush(new Sample("1", null));
        Sample second = sampleRepository.saveAndFlush(new Sample("2", null));
        sampleRepository.saveAndFlush(new Sample("3", null));

        List<Sample> firstPage = sampleRepository.findByOrderByIdDesc(PageRequest.of(0, 2));
        assertThat(firstPage).extracting(Sample::getTitle).containsExactly("3", "2");

        List<Sample> nextPage = sampleRepository.findByIdLessThanOrderByIdDesc(second.getId(), PageRequest.of(0, 2));
        assertThat(nextPage).extracting(Sample::getTitle).containsExactly("1");
        assertThat(first.getId()).isEqualTo(1L);
    }
}
