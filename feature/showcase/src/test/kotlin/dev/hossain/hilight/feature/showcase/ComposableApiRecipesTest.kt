package dev.hossain.hilight.feature.showcase

import com.google.common.truth.Truth.assertThat
import dev.hossain.hilight.core.highlight.ComposeHighlightInfo
import dev.hossain.hilight.feature.showcase.model.ComposableApiRecipes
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
        }
    }
}
