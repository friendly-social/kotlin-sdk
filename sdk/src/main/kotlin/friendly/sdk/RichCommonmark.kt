package friendly.sdk

import org.commonmark.node.AbstractVisitor
import org.commonmark.node.HtmlInline
import org.commonmark.node.Image
import org.commonmark.parser.Parser

public object RichCommonmark {
    private val parser = Parser.builder().build()

    public sealed interface ExtractEntitiesResult {
        public data class Fail(val message: String) : ExtractEntitiesResult
        public data class Ok(val entities: List<RichEntityId>) :
            ExtractEntitiesResult
    }

    public fun extractEntities(markdown: String): ExtractEntitiesResult {
        val node = parser.parse(markdown)
        val entities = mutableListOf<RichEntityId>()
        var fail: ExtractEntitiesResult.Fail? = null
        node.accept(object : AbstractVisitor() {
            override fun visit(htmlInline: HtmlInline) {
                if (fail != null) return
                when (val result = extractHtmlId(htmlInline)) {
                    is Skip -> return
                    is Fail -> fail = ExtractEntitiesResult.Fail(result.message)
                    is Ok -> {
                        entities += result.id
                    }
                }
            }
            override fun visit(image: Image) {
                if (fail != null) return
                when (val result = extractMarkdownId(image)) {
                    is Skip -> return
                    is Fail -> fail = ExtractEntitiesResult.Fail(result.message)
                    is Ok -> {
                        entities += result.id
                    }
                }
            }
        })
        if (fail != null) return fail
        return ExtractEntitiesResult.Ok(entities)
    }

    public sealed interface ExtractHtmlId {
        public data object Skip : ExtractHtmlId
        public data class Fail(val message: String) : ExtractHtmlId
        public data class Ok(val id: RichEntityId) : ExtractHtmlId
    }

    public fun extractHtmlId(htmlInline: HtmlInline): ExtractHtmlId {
        val source = htmlInline.literal
        val prefix = "<friendly-entity "
        if (!source.startsWith(prefix)) return ExtractHtmlId.Skip
        var index = prefix.length
        while (true) {
            if (source.getOrNull(index)?.isWhitespace() != true) break
            index++
        }
        val idPrefix = "id=\""
        if (!source.startsWith(idPrefix, index)) {
            return ExtractHtmlId.Fail(
                "Expected attribute id at $index. " +
                    "Value must be surrounded with double-quotes",
            )
        }
        index += idPrefix.length
        if (source.getOrNull(index)?.isDigit() != true) {
            return ExtractHtmlId.Fail(
                "Expected positive number for id at $index",
            )
        }
        val numberString = StringBuilder(source[index].toString())
        index++
        while (true) {
            val char = source.getOrNull(index) ?: break
            if (!char.isDigit()) break
            numberString.append(char)
            index++
        }
        val number = numberString.toString().toLongOrNull()
            ?: return ExtractHtmlId.Fail("Int64 number overflow at $index")
        if (source.getOrNull(index) != '"') {
            return ExtractHtmlId.Fail("Expected quote closure $index")
        }
        index++
        while (true) {
            if (source.getOrNull(index)?.isWhitespace() != true) break
            index++
        }
        if (source.getOrNull(index) != '>') {
            return ExtractHtmlId.Fail("Expected >")
        }
        val id = RichEntityId(number)
        return ExtractHtmlId.Ok(id)
    }

    private val imageEntityPrefix = "friendly://entity?id="

    public sealed interface ExtractMarkdownId {
        public data object Skip : ExtractMarkdownId
        public data class Fail(val message: String) : ExtractMarkdownId
        public data class Ok(val id: RichEntityId) : ExtractMarkdownId
    }

    public fun extractMarkdownId(image: Image): ExtractMarkdownId {
        if (!image.destination.startsWith(imageEntityPrefix)) {
            return ExtractMarkdownId.Skip
        }
        val idString = image.destination.removePrefix(imageEntityPrefix)
        val idLong = idString.toLongOrNull()
        if (idLong == null) {
            return ExtractMarkdownId.Fail("'id' must be a number")
        }
        val id = RichEntityId(idLong)
        return ExtractMarkdownId.Ok(id)
    }
}
