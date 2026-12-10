package com.rex.api.internal.skeleton.persistence.jdbc.repository.main

import com.rex.api.internal.skeleton.persistence.jdbc.entity.main.ProductJdbcEntity
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

/**
 * 상품 JDBC 리포지토리 — Spring Data JDBC 가 실행하는 인터페이스 형태(`.claude/rules/conventions.md` 「데이터베이스」 4).
 * 데이터소스는 `MainJdbcConfiguration` 의 `jdbcOperationsRef`·`dataAccessStrategyRef` 가 고른다.
 */
@Repository
interface ProductJdbcRepository : CrudRepository<ProductJdbcEntity, Long> {
    /** 카테고리의 판매 중 상품 ID 목록. */
    @Query(
        """
SELECT  prd.product_id
FROM    product AS prd
WHERE   prd.category_id = :CATEGORY_ID
AND     prd.status = 'OnSale'
;
        """,
    )
    fun findAllProductIdByCategoryId(
        @Param("CATEGORY_ID") categoryId: Long,
    ): List<Long>
}