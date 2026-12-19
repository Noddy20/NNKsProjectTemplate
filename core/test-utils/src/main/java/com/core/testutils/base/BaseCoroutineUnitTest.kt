package com.core.testutils.base

import androidx.annotation.CallSuper
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.core.multithreading.coroutines.DispatchersProvider
import com.core.testutils.rule.MainCoroutineRule
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.serialization.json.Json
import org.junit.Before
import org.junit.Rule
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
abstract class BaseCoroutineUnitTest {

    @get:Rule
    var mainCoroutineRule = MainCoroutineRule()

    @get:Rule
    var instantExecutorRule = InstantTaskExecutorRule()

    protected lateinit var dispatchersProvider: DispatchersProvider

    protected val json by lazy { Json { ignoreUnknownKeys = true } }

    @Before
    @CallSuper
    open fun setup() {
        setupDispatcherProvider()
    }

    private fun setupDispatcherProvider() {
        dispatchersProvider = mock()

        whenever(dispatchersProvider.io)
            .thenReturn(mainCoroutineRule.testDispatcher)
        whenever(dispatchersProvider.default)
            .thenReturn(mainCoroutineRule.testDispatcher)
        whenever(dispatchersProvider.unconfined)
            .thenReturn(mainCoroutineRule.testDispatcher)
        whenever(dispatchersProvider.main)
            .thenReturn(mainCoroutineRule.testDispatcher)
    }

    protected inline fun <reified T> readResourcesJson(fileName: String): T =
        json.decodeFromString<T>(readResourcesJsonString(fileName))

    protected fun readResourcesJsonString(fileName: String): String = File("src/test/resources/$fileName").readText()
}
