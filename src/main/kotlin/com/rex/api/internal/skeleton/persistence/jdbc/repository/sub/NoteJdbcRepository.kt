package com.rex.api.internal.skeleton.persistence.jdbc.repository.sub

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations
import org.springframework.stereotype.Repository

@Repository
class NoteJdbcRepository(
    @param:Qualifier("subNamedParameterJdbcOperations")
    private val namedParameterJdbcOperations: NamedParameterJdbcOperations,
) {
    fun findAllIdsByTitle(title: String): List<Long> = namedParameterJdbcOperations.queryForList(
        """
SELECT  nt.id
FROM    note AS nt
WHERE   nt.title = :TITLE
;
        """.trimIndent(),
        MapSqlParameterSource("TITLE", title),
        Long::class.javaObjectType,
    ).filterNotNull()

    fun countByTitle(title: String): Int = namedParameterJdbcOperations.queryForObject(
        """
SELECT  COUNT(*)
FROM    note AS nt
WHERE   nt.title = :TITLE
;
        """.trimIndent(),
        MapSqlParameterSource("TITLE", title),
        Int::class.javaObjectType,
    ) ?: 0
}