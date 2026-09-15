package dev.hossain.hilight.core.testing

import dev.hossain.hilight.core.data.AppVersionService

class FakeAppVersionService(
    var version: String = "0.7.0 (debug)",
) : AppVersionService {
    override fun getApplicationVersion(): String = version
}
