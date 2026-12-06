package hmcompose

import androidx.compose.runtime.Composable

/** No system back gesture on this platform; overlays are dismissed by their own controls. */
@Composable
internal actual fun HmBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit
