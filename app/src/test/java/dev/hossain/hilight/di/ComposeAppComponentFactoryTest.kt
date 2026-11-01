package dev.hossain.hilight.di

import android.app.Activity
import android.app.Application
import dev.hossain.hilight.HilightApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * A dummy [Activity] with a public default constructor used to verify fallback and
 * provider-based instantiation in [ComposeAppComponentFactory].
 */
class DummyTestActivity : Activity()

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ComposeAppComponentFactoryTest {
    private val factory = ComposeAppComponentFactory()

    @Before
    fun setUp() {
        ComposeAppComponentFactory.activityProviders = emptyMap()
    }

    @Test
    fun instantiateApplicationCompat_withBaseApplication_succeedsWithoutClassCastException() {
        val classLoader = javaClass.classLoader!!
        val app = factory.instantiateApplicationCompat(classLoader, Application::class.java.name)

        assertNotNull(app)
        assertEquals(Application::class.java, app.javaClass)
        assertTrue(
            "activityProviders should remain empty when base Application is instantiated",
            ComposeAppComponentFactory.activityProviders.isEmpty(),
        )
    }

    @Test
    fun instantiateApplicationCompat_withHilightApp_succeedsAndPopulatesActivityProviders() {
        val classLoader = javaClass.classLoader!!
        val app = factory.instantiateApplicationCompat(classLoader, HilightApp::class.java.name)

        assertNotNull(app)
        assertTrue(app is HilightApp)
        assertTrue(
            "activityProviders should be populated when HilightApp is instantiated",
            ComposeAppComponentFactory.activityProviders.isNotEmpty(),
        )
    }

    @Test
    fun instantiateActivityCompat_whenProvidersEmpty_delegatesToSuper() {
        val classLoader = javaClass.classLoader!!
        val activity =
            factory.instantiateActivityCompat(
                classLoader,
                DummyTestActivity::class.java.name,
                null,
            )

        assertNotNull(activity)
        assertTrue(activity is DummyTestActivity)
    }

    @Test
    fun instantiateActivityCompat_whenProviderAvailable_returnsInstanceFromProvider() {
        val classLoader = javaClass.classLoader!!
        val injectedInstance = DummyTestActivity()
        ComposeAppComponentFactory.activityProviders =
            mapOf(DummyTestActivity::class to { injectedInstance })

        val activity =
            factory.instantiateActivityCompat(
                classLoader,
                DummyTestActivity::class.java.name,
                null,
            )

        assertNotNull(activity)
        assertSame(injectedInstance, activity)
    }
}
