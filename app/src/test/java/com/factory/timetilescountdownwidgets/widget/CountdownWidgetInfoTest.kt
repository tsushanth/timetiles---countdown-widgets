package com.factory.timetilescountdownwidgets.widget

import android.app.Application
import android.appwidget.AppWidgetProviderInfo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.factory.timetilescountdownwidgets.R
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import kotlin.test.assertEquals

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class CountdownWidgetInfoTest {

    @Test
    fun `widget is reconfigurable and still requires first-time setup`() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        context.resources.getXml(R.xml.countdown_widget_info).use { parser ->
            while (parser.eventType != XmlPullParser.START_TAG) parser.next()
            val features = parser.getAttributeIntValue(
                "http://schemas.android.com/apk/res/android", "widgetFeatures", 0
            )
            // Exact match: WIDGET_FEATURE_CONFIGURATION_OPTIONAL must not be set.
            assertEquals(AppWidgetProviderInfo.WIDGET_FEATURE_RECONFIGURABLE, features)
        }
    }
}
