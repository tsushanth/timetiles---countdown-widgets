package com.factory.timetilescountdownwidgets.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.GlanceTheme
import androidx.glance.layout.Spacer
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.unit.ColorProvider
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.factory.timetilescountdownwidgets.MainActivity
import com.factory.timetilescountdownwidgets.data.CountdownEvent
import com.factory.timetilescountdownwidgets.navigation.EXTRA_EVENT_ID
import com.factory.timetilescountdownwidgets.util.countdownRepository
import com.factory.timetilescountdownwidgets.util.effectiveTargetMillis
import com.factory.timetilescountdownwidgets.util.parseAccentColor
import com.factory.timetilescountdownwidgets.util.remainingTime

val WIDGET_EVENT_ID_KEY = longPreferencesKey("selected_event_id")

// Glance copies action parameters into the launch intent's extras under the key name.
private val EventIdParamKey = ActionParameters.Key<Long>(EXTRA_EVENT_ID)

class CountdownWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Single
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = context.countdownRepository()
        val initialEvents = repository.getAllOnce()
        val eventsFlow = repository.observeAll()

        provideContent {
            // Observe so a still-running session (where updateAll only recomposes) shows edits.
            val allEvents by eventsFlow.collectAsState(initial = initialEvents)
            val prefs = currentState<Preferences>()
            val selectedId = prefs[WIDGET_EVENT_ID_KEY]
            val event = pickWidgetEvent(allEvents, selectedId, System.currentTimeMillis())

            GlanceTheme {
                WidgetContent(event)
            }
        }
    }
}

@Composable
private fun WidgetContent(event: CountdownEvent?) {
    val now = System.currentTimeMillis()
    val openAppDescription = if (event == null) {
        "Open TimeTiles to add a countdown"
    } else {
        "Open TimeTiles, ${event.emoji} ${event.title}"
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.background)
            .padding(16.dp)
            .semantics { contentDescription = openAppDescription }
            .clickable(
                if (event == null) {
                    actionStartActivity<MainActivity>()
                } else {
                    actionStartActivity<MainActivity>(actionParametersOf(EventIdParamKey to event.id))
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (event == null) {
            Text(
                text = "Add a countdown in TimeTiles",
                style = TextStyle(color = GlanceTheme.colors.onBackground, fontSize = 14.sp)
            )
        } else {
            val target = effectiveTargetMillis(event, now)
            val remaining = remainingTime(target, now)
            val accent = parseAccentColor(event.colorHex)?.let { ColorProvider(it) }
                ?: GlanceTheme.colors.primary

            // Accent bar in the event colour; text stays on theme colours for contrast.
            Spacer(modifier = GlanceModifier.width(32.dp).height(4.dp).background(accent))
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = "${event.emoji} ${event.title}",
                style = TextStyle(
                    color = GlanceTheme.colors.onBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            )
            Text(
                text = widgetCountdownLabel(remaining),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
