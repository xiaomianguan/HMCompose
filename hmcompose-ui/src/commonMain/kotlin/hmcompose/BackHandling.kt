package hmcompose

import androidx.compose.runtime.Composable

/**
 * Calls [onBack] for the system back gesture while [enabled]. Overlays use it so back dismisses a dialog or
 * sheet before it reaches the app's navigation. Android uses the activity's back
 * dispatcher; desktop and iOS have no system back gesture here.
 */
@Composable
internal expect fun HmBackHandler(enabled: Boolean, onBack: () -> Unit)
