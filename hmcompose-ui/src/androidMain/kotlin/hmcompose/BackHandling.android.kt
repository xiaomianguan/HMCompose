package hmcompose

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
internal actual fun HmBackHandler(enabled: Boolean, onBack: () -> Unit) = BackHandler(enabled, onBack)
