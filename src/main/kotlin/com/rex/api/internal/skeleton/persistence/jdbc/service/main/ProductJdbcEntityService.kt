package com.rex.api.internal.skeleton.persistence.jdbc.service.main

import com.rex.api.internal.skeleton.annotation.CacheableNullSafe
import com.rex.api.internal.skeleton.persistence.jdbc.repository.main.ProductJdbcRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Transactional(readOnly = true, transactionManager = "mainTransactionManager")
@Service
class ProductJdbcEntityService(
    private val productJdbcRepository: ProductJdbcRepository,
) {
    // #region getAllProductIdByCategoryId
    @CacheableNullSafe(value = ["ProductIdList"], key = "#categoryId")
    fun getAllProductIdByCategoryId(categoryId: Long): List<Long> = productJdbcRepository.findAllProductIdByCategoryId(categoryId)
    // #endregion getAllProductIdByCategoryId
}