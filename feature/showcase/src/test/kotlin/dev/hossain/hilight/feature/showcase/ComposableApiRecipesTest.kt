package dev.hossain.hilight.feature.showcase

import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.highlight.ComposeHighlightInfo
import dev.hossain.hilight.feature.showcase.model.ComposableApiRecipes
import dev.hossain.hilight.feature.showcase.model.ComposableRecipeId
import org.junit.Test

class ComposableApiRecipesTest {
    @Test
    fun `gradle coordinate matches ComposeHighlightInfo coordinate`() {
        assertThat(ComposableApiRecipes.GRADLE_DEPENDENCY_COORDINATE)
            .isEqualTo(ComposeHighlightInfo.GRADLE_COORDINATE)
        assertThat(ComposableApiRecipes.GRADLE_KOTLIN_DSL)
            .isEqualTo("implementation(\"${ComposeHighlightInfo.GRADLE_COORDINATE}\")")
    }

    @Test
    fun `all recipes reference current gradle coordinate in sample snippets`() {
        for (recipe in ComposableApiRecipes.allRecipes) {
            assertThat(recipe.composeSnippet).contains(ComposeHighlightInfo.GRADLE_COORDINATE)
            assertThat(recipe.docsUrl).startsWith("https://hossain-khan.github.io/android-compose-highlight/reference/")
        }
    }

    @Test
    fun `editor recipe parameters match library defaults`() {
        val editorRecipe =
            ComposableApiRecipes.getRecipe(
                ComposableRecipeId.SYNTAX_HIGHLIGHTED_TEXT_EDITOR,
            )
        val params = editorRecipe.keyParameters.toMap()

        assertThat(params).containsKey("debounceMs")
        assertThat(params["debounceMs"]).contains("150 ms")

        assertThat(params).containsKey("escapeKeyClearsFocus")
        assertThat(params).containsKey("contentPadding")
        assertThat(params).containsKey("tabKeyInterceptionEnabled")
    }

    @Test
    fun `code block recipe parameters include placeholder and style`() {
        val codeRecipe =
            ComposableApiRecipes.getRecipe(
                ComposableRecipeId.SYNTAX_HIGHLIGHTED_CODE,
            )
        val params = codeRecipe.keyParameters.toMap()

        assertThat(params).containsKey("style")
        assertThat(params).containsKey("lineConfig")
        assertThat(params).containsKey("gutterContent")
        assertThat(params).containsKey("placeholder")
        assertThat(params).containsKey("onCopyClick")
    }

    @Test
    fun `streaming recipe parameters include lineConfig and gutterContent`() {
        val streamingRecipe =
            ComposableApiRecipes.getRecipe(
                ComposableRecipeId.STREAMING_SYNTAX_HIGHLIGHTED_CODE,
            )
        val params = streamingRecipe.keyParameters.toMap()

        assertThat(params).containsKey("style")
        assertThat(params).containsKey("lineConfig")
        assertThat(params).containsKey("gutterContent")
    }
}
