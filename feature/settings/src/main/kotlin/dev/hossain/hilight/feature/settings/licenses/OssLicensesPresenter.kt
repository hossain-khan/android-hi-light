package dev.hossain.hilight.feature.settings.licenses

import androidx.compose.runtime.Composable
import com.slack.circuit.codegen.annotations.CircuitInject
import com.slack.circuit.runtime.Navigator
import dev.hossain.hilight.core.screens.OssLicensesScreen
import dev.zacsweers.metro.AppScope

val OSS_LICENSES_DATA: List<OssLicenseItem> =
    listOf(
        OssLicenseItem(
            name = "Highlight.js",
            developer = "Ivan Sagalaev and contributors",
            licenseType = "BSD 3-Clause",
            licenseText =
                """
                BSD 3-Clause License

                Copyright (c) 2006, Ivan Sagalaev.
                All rights reserved.

                Redistribution and use in source and binary forms, with or without
                modification, are permitted provided that the following conditions are met:

                * Redistributions of source code must retain the above copyright notice, this
                  list of conditions and the following disclaimer.

                * Redistributions in binary form must reproduce the above copyright notice,
                  this list of conditions and the following disclaimer in the documentation
                  and/or other materials provided with the distribution.

                * Neither the name of the copyright holder nor the names of its
                  contributors may be used to endorse or promote products derived from
                  this software without specific prior written permission.

                THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
                AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
                IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
                DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
                FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
                DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
                SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
                CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
                OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
                OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
                """.trimIndent(),
            url = "https://highlightjs.org",
        ),
        OssLicenseItem(
            name = "compose-highlight",
            developer = "Hossain Khan",
            licenseType = "Apache 2.0",
            licenseText =
                """
                Copyright 2024 Hossain Khan

                Licensed under the Apache License, Version 2.0 (the "License");
                you may not use this file except in compliance with the License.
                You may obtain a copy of the License at

                    https://www.apache.org/licenses/LICENSE-2.0

                Unless required by applicable law or agreed to in writing, software
                distributed under the License is distributed on an "AS IS" BASIS,
                WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
                See the License for the specific language governing permissions and
                limitations under the License.
                """.trimIndent(),
            url = "https://github.com/hossain-khan/android-compose-highlight",
        ),
        OssLicenseItem(
            name = "Jetpack Compose",
            developer = "The Android Open Source Project",
            licenseType = "Apache 2.0",
            licenseText =
                """
                Copyright (C) 2019 The Android Open Source Project

                Licensed under the Apache License, Version 2.0 (the "License");
                you may not use this file except in compliance with the License.
                You may obtain a copy of the License at

                    https://www.apache.org/licenses/LICENSE-2.0

                Unless required by applicable law or agreed to in writing, software
                distributed under the License is distributed on an "AS IS" BASIS,
                WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
                See the License for the specific language governing permissions and
                limitations under the License.
                """.trimIndent(),
            url = "https://developer.android.com/jetpack/compose",
        ),
        OssLicenseItem(
            name = "Circuit",
            developer = "Slack Technologies, LLC",
            licenseType = "Apache 2.0",
            licenseText =
                """
                Copyright (C) 2022 Slack Technologies, LLC

                Licensed under the Apache License, Version 2.0 (the "License");
                you may not use this file except in compliance with the License.
                You may obtain a copy of the License at

                    https://www.apache.org/licenses/LICENSE-2.0

                Unless required by applicable law or agreed to in writing, software
                distributed under the License is distributed on an "AS IS" BASIS,
                WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
                See the License for the specific language governing permissions and
                limitations under the License.
                """.trimIndent(),
            url = "https://github.com/slackhq/circuit",
        ),
        OssLicenseItem(
            name = "Metro",
            developer = "Zac Sweers",
            licenseType = "Apache 2.0",
            licenseText =
                """
                Copyright (C) 2024 Zac Sweers

                Licensed under the Apache License, Version 2.0 (the "License");
                you may not use this file except in compliance with the License.
                You may obtain a copy of the License at

                    https://www.apache.org/licenses/LICENSE-2.0

                Unless required by applicable law or agreed to in writing, software
                distributed under the License is distributed on an "AS IS" BASIS,
                WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
                See the License for the specific language governing permissions and
                limitations under the License.
                """.trimIndent(),
            url = "https://github.com/ZacSweers/metro",
        ),
        OssLicenseItem(
            name = "OkHttp",
            developer = "Square, Inc.",
            licenseType = "Apache 2.0",
            licenseText =
                """
                Copyright 2019 Square, Inc.

                Licensed under the Apache License, Version 2.0 (the "License");
                you may not use this file except in compliance with the License.
                You may obtain a copy of the License at

                    https://www.apache.org/licenses/LICENSE-2.0

                Unless required by applicable law or agreed to in writing, software
                distributed under the License is distributed on an "AS IS" BASIS,
                WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
                See the License for the specific language governing permissions and
                limitations under the License.
                """.trimIndent(),
            url = "https://square.github.io/okhttp/",
        ),
        OssLicenseItem(
            name = "Retrofit",
            developer = "Square, Inc.",
            licenseType = "Apache 2.0",
            licenseText =
                """
                Copyright 2013 Square, Inc.

                Licensed under the Apache License, Version 2.0 (the "License");
                you may not use this file except in compliance with the License.
                You may obtain a copy of the License at

                    https://www.apache.org/licenses/LICENSE-2.0

                Unless required by applicable law or agreed to in writing, software
                distributed under the License is distributed on an "AS IS" BASIS,
                WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
                See the License for the specific language governing permissions and
                limitations under the License.
                """.trimIndent(),
            url = "https://square.github.io/retrofit/",
        ),
        OssLicenseItem(
            name = "Room",
            developer = "The Android Open Source Project",
            licenseType = "Apache 2.0",
            licenseText =
                """
                Copyright (C) 2017 The Android Open Source Project

                Licensed under the Apache License, Version 2.0 (the "License");
                you may not use this file except in compliance with the License.
                You may obtain a copy of the License at

                    https://www.apache.org/licenses/LICENSE-2.0

                Unless required by applicable law or agreed to in writing, software
                distributed under the License is distributed on an "AS IS" BASIS,
                WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
                See the License for the specific language governing permissions and
                limitations under the License.
                """.trimIndent(),
            url = "https://developer.android.com/training/data-storage/room",
        ),
    )

@CircuitInject(OssLicensesScreen::class, AppScope::class)
@Composable
fun OssLicensesPresenter(navigator: Navigator): OssLicensesState =
    OssLicensesState(
        licenses = OSS_LICENSES_DATA,
        eventSink = { event ->
            when (event) {
                OssLicensesEvent.NavigateBack -> navigator.pop()
            }
        },
    )
