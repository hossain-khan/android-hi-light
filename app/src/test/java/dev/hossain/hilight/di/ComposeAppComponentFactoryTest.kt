package dev.hossain.hilight.di

import android.app.Application
import dev.hossain.hilight.HilightApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ComposeAppComponentFactoryTest {
    private val factory = ComposeAppComponentFactory()

    @Test
    fun instantiateApplicationCompat_withBaseApplication_succeedsWithoutClassCastException() {
        val classLoader = javaClass.classLoader!!
        val app = factory.instantiateApplicationCompat(classLoader, Application::class.java.name)

        assertNotNull(app)
        assertEquals(Application::class.java, app.javaClass)
    }

    @Test
    fun instantiateApplicationCompat_withHilightApp_succeedsAndInstantiatesHilightApp() {
        val classLoader = javaClass.classLoader!!
        val app = factory.instantiateApplicationCompat(classLoader, HilightApp::class.java.name)

        assertNotNull(app)
        assertTrue(app is HilightApp)
    }
}
