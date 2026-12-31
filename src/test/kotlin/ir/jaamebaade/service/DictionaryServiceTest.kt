package ir.jaamebaade.service

import ir.jaamebaade.model.Word
import ir.jaamebaade.repository.WordRepository
import ir.jaamebaade.request.WordMeaningRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.data.domain.PageRequest

class DictionaryServiceTest {
    private val repository = Mockito.mock(WordRepository::class.java)
    private val service = DictionaryService(repository)

    @Test fun exactLookupKeepsDefinition() {
        Mockito.`when`(repository.findAllByName("دل")).thenReturn(listOf(Word().apply {
            name = "دل"; meaning = "قلب"
        }))
        assertEquals("قلب", service.getWordMeaning(WordMeaningRequest("دل")).meaning)
    }

    @Test fun missingInflectionOffersHeadwordWithoutInventingDefinition() {
        Mockito.`when`(repository.findAllByName("کتاب")).thenReturn(listOf(Word().apply {
            name = "کتاب"; meaning = "نوشته"
        }))
        Mockito.`when`(repository.suggestByPrefix("کتاب", PageRequest.of(0, 8))).thenReturn(listOf("کتابخانه"))
        val result = service.getWordMeaning(WordMeaningRequest("کتاب‌ها"))
        assertEquals("", result.meaning)
        assertEquals(listOf("کتاب", "کتابخانه"), result.suggestions)
    }
}
