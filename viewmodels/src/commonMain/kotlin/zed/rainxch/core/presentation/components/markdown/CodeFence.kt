package zed.rainxch.core.presentation.components.markdown

import dev.snipme.highlights.model.SyntaxLanguage
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode

/** A longer block stays without colors. */
const val MAX_HIGHLIGHTABLE_CHARS = 16_000

fun extractFenceContent(
    node: ASTNode,
    content: String,
): Pair<SyntaxLanguage, String> {
    var language: SyntaxLanguage = SyntaxLanguage.DEFAULT
    val body = StringBuilder()
    var sawContent = false
    node.children.forEach { child ->
        when (child.type) {
            MarkdownTokenTypes.FENCE_LANG -> {
                val hint =
                    content
                        .substring(child.startOffset, child.endOffset)
                        .trim()
                        .lowercase()
                language = languageOf(hint)
            }

            MarkdownTokenTypes.CODE_FENCE_CONTENT -> {
                if (sawContent) body.append('\n')
                body.append(content.substring(child.startOffset, child.endOffset))
                sawContent = true
            }

            MarkdownTokenTypes.EOL -> {
                if (sawContent) body.append('\n')
            }

            else -> {}
        }
    }
    return language to body.toString()
}

private fun languageOf(hint: String): SyntaxLanguage =
    when (hint) {
        "kt", "kotlin", "kts" -> SyntaxLanguage.KOTLIN
        "java" -> SyntaxLanguage.JAVA
        "py", "python" -> SyntaxLanguage.PYTHON
        "js", "javascript", "node", "nodejs" -> SyntaxLanguage.JAVASCRIPT
        "ts", "typescript" -> SyntaxLanguage.TYPESCRIPT
        "rs", "rust" -> SyntaxLanguage.RUST
        "swift" -> SyntaxLanguage.SWIFT
        "cs", "csharp", "c#" -> SyntaxLanguage.CSHARP
        "rb", "ruby" -> SyntaxLanguage.RUBY
        "perl", "pl" -> SyntaxLanguage.PERL
        "sh", "bash", "zsh", "shell" -> SyntaxLanguage.SHELL
        "coffee", "coffeescript" -> SyntaxLanguage.COFFEESCRIPT
        "dart" -> SyntaxLanguage.DART
        else -> SyntaxLanguage.DEFAULT
    }
