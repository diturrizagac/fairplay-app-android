package com.iturrizaga.fairplay.features.appconfig

import com.iturrizaga.fairplay.core.models.AppConfig
import com.iturrizaga.fairplay.core.network.config.ConfigAPI

sealed class AppConfigAction {
    data object Load : AppConfigAction()
    data class Loaded(val config: AppConfig, val generation: Long) : AppConfigAction()
    data class Failed(val generation: Long) : AppConfigAction()
}
data class AppConfigState(val config: AppConfig = AppConfig(), val generation: Long = 0)
fun appConfigReducer(state: AppConfigState, action: AppConfigAction): AppConfigState = when (action) {
    // The last known flags stay in place while a reload runs, and when it fails.
    AppConfigAction.Load -> state.copy(generation = state.generation + 1)
    is AppConfigAction.Failed -> state
    is AppConfigAction.Loaded -> if (action.generation == state.generation) state.copy(config = action.config) else state
}
suspend fun appConfigEffect(state: AppConfigState, action: AppConfigAction, api: ConfigAPI): List<AppConfigAction> =
    if (action == AppConfigAction.Load) try { listOf(AppConfigAction.Loaded(api.fetchConfig(), state.generation)) }
    catch (e: kotlinx.coroutines.CancellationException) { throw e }
    catch (_: Exception) { listOf(AppConfigAction.Failed(state.generation)) } else emptyList()
