package ir.jaamebaade.repository

import ir.jaamebaade.model.Word
import org.springframework.data.repository.CrudRepository
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface WordRepository : CrudRepository<Word, Int> {
    fun findAllByName(name: String): List<Word>

    @Query("select distinct w.name from Word w where w.name like concat(:prefix, '%') order by w.name")
    fun suggestByPrefix(@Param("prefix") prefix: String, pageable: Pageable): List<String>
}