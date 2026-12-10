package com.rex.api.internal.skeleton.persistence.jdbc.sub

import com.rex.api.internal.skeleton.config.IntegrationTestConfiguration
import com.rex.api.internal.skeleton.config.TestcontainersConfiguration
import com.rex.api.internal.skeleton.persistence.jdbc.repository.sub.NoteJdbcRepository
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.context.ContextConfiguration
import org.springframework.transaction.annotation.Transactional

/**
 * NoteJdbcRepository 를 실제 MySQL(Testcontainers)에서 실행한다 — SQL·바인드·데이터소스 배선을 함께 확인한다.
 */
@SpringBootTest
@ActiveProfiles("testcontainers")
@Import(IntegrationTestConfiguration::class)
@ContextConfiguration(initializers = [TestcontainersConfiguration.Initializer::class])
@Transactional(transactionManager = "subTransactionManager")
class NoteJdbcRepositoryIntegrationTest(
    private val repository: NoteJdbcRepository,
    @param:Qualifier("subJdbcTemplate") private val jdbcTemplate: JdbcTemplate,
) : BehaviorSpec({
    /** 메모 한 행을 넣고 그 ID 를 돌려준다. */
    fun insertNote(title: String): Long {
        jdbcTemplate.update("INSERT INTO note (title, content) VALUES (?, NULL)", title)
        return jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long::class.java) ?: error("LAST_INSERT_ID 없음")
    }

    Given("sub 스키마에 같은 제목의 메모 둘과 다른 제목 하나가 있다") {
        val title = "jdbc-repository-note"
        val ids = listOf(insertNote(title), insertNote(title))
        insertNote("$title-other")

        When("제목으로 조회하면") {
            Then("findAllIdsByTitle 은 그 제목으로 넣은 ID 둘, countByTitle 은 2") {
                repository.findAllIdsByTitle(title) shouldContainExactlyInAnyOrder ids
                repository.countByTitle(title) shouldBe 2
            }
        }

        When("없는 제목으로 조회하면") {
            Then("빈 목록과 0") {
                repository.findAllIdsByTitle("$title-absent").shouldBeEmpty()
                repository.countByTitle("$title-absent") shouldBe 0
            }
        }
    }
})