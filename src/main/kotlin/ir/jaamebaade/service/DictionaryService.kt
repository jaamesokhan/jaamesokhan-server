package ir.jaamebaade.service

import ir.jaamebaade.dto.WordDto
import ir.jaamebaade.repository.WordRepository
import ir.jaamebaade.request.WordMeaningRequest
import org.springframework.cache.annotation.Cacheable
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
open class DictionaryService(
    private val wordRepository: WordRepository,
) {
    @Cacheable(value = ["wordMeaning"], key = "#wordMeaningRequest.word")
    open fun getWordMeaning(wordMeaningRequest: WordMeaningRequest): WordDto {
        val original = wordMeaningRequest.word.trim()
        if (original.isBlank() || original.length > 100) return WordDto(original, "")
        val normalized = normalizeWord(original)
        val variants = listOf(original, normalized, normalized.replace("‌", ""), normalized.replace("‌", " "))
            .filter { it.isNotBlank() }.distinct()
        val words = variants.firstNotNullOfOrNull { variant ->
            wordRepository.findAllByName(variant).takeIf { it.isNotEmpty() }
        }
        if (words != null) {
            return WordDto(words.first().name ?: original, words.mapNotNull { it.meaning }.joinToString("\n").trim())
        }

        // Do not present a guessed stem as an exact definition. Offer real dictionary
        // headwords for the reader to choose instead. Bound every query and reject LIKE wildcards.
        val compact = normalized.replace("‌", "").replace(" ", "")
        val stems = buildList {
            add(compact)
            listOf("نمی", "می").forEach { prefix ->
                if (compact.startsWith(prefix)) add(compact.removePrefix(prefix))
            }
            listOf("ترین", "های", "ها", "تر", "مان", "تان", "شان", "م", "ت", "ش").forEach { suffix ->
                if (compact.endsWith(suffix)) add(compact.removeSuffix(suffix))
            }
        }.distinct().filter { it.length >= 2 && it.all(Char::isLetter) }
        val choices = linkedSetOf<String>()
        for (stem in stems.take(8)) {
            if (choices.size >= 8) break
            wordRepository.findAllByName(stem).mapNotNullTo(choices) { it.name }
            choices += wordRepository.suggestByPrefix(stem, PageRequest.of(0, 8))
        }
        return WordDto(original, "", choices.take(8))
    }

    private fun normalizeWord(word: String): String =
        word.replace(Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670]"), "")
            .replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک').trim()
}
