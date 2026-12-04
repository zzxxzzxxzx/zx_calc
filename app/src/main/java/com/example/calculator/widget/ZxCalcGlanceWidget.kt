package com.example.calculator.widget

import android.content.Context
import android.os.Build
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.material3.ColorProviders
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.calculator.engine.CalculatorEngine
import com.example.calculator.engine.EvalResult
import com.example.calculator.model.AngleMode

data class WidgetCalcState(
    val expression: String = "",
    val result: String = "",
    val isError: Boolean = false,
    val justEvaluated: Boolean = false
)

object WidgetCalculatorReducer {

    private val operators = setOf('+', '-', '×', '÷', '*', '/')

    fun reduce(current: WidgetCalcState, key: String): WidgetCalcState {
        return when (key) {
            "C" -> WidgetCalcState()
            "⌫" -> {
                if (current.expression.isEmpty() || current.isError) {
                    WidgetCalcState()
                } else {
                    val nextExpr = current.expression.dropLast(1)
                    val preview = CalculatorEngine.evaluatePreview(nextExpr, AngleMode.DEG) ?: ""
                    WidgetCalcState(
                        expression = nextExpr,
                        result = preview,
                        isError = false,
                        justEvaluated = false
                    )
                }
            }
            "=" -> {
                if (current.expression.isEmpty()) return current
                val openCount = current.expression.count { it == '(' }
                val closeCount = current.expression.count { it == ')' }
                val balanced = if (openCount > closeCount) {
                    current.expression + ")".repeat(openCount - closeCount)
                } else {
                    current.expression
                }
                when (val eval = CalculatorEngine.evaluate(balanced, AngleMode.DEG)) {
                    is EvalResult.Success -> WidgetCalcState(
                        expression = balanced,
                        result = eval.formatted,
                        isError = false,
                        justEvaluated = true
                    )
                    is EvalResult.Error -> WidgetCalcState(
                        expression = balanced,
                        result = eval.message,
                        isError = true,
                        justEvaluated = false
                    )
                }
            }
            "+", "-", "×", "÷" -> {
                val base = when {
                    current.isError -> ""
                    current.justEvaluated && current.result.isNotEmpty() -> current.result.replace(",", "")
                    else -> current.expression
                }
                if (base.isEmpty()) {
                    if (key == "-") {
                        return WidgetCalcState(expression = "-", result = "", isError = false, justEvaluated = false)
                    }
                    return current
                }
                val nextExpr = if (base.last() in operators) {
                    base.dropLast(1) + key
                } else {
                    base + key
                }
                val preview = CalculatorEngine.evaluatePreview(nextExpr, AngleMode.DEG) ?: ""
                WidgetCalcState(
                    expression = nextExpr,
                    result = preview,
                    isError = false,
                    justEvaluated = false
                )
            }
            "%" -> {
                if (current.expression.isEmpty() || current.isError) return current
                val base = if (current.justEvaluated && current.result.isNotEmpty()) {
                    current.result.replace(",", "")
                } else {
                    current.expression
                }
                if (base.isEmpty() || base.last() in operators) return current
                val nextExpr = "$base%"
                val preview = CalculatorEngine.evaluatePreview(nextExpr, AngleMode.DEG) ?: ""
                WidgetCalcState(
                    expression = nextExpr,
                    result = preview,
                    isError = false,
                    justEvaluated = false
                )
            }
            "." -> {
                val base = if (current.justEvaluated || current.isError) "" else current.expression
                val lastOpIndex = base.lastIndexOfAny(charArrayOf('+', '-', '×', '÷', '*', '/', '%'))
                val segment = if (lastOpIndex == -1) base else base.substring(lastOpIndex + 1)
                if (segment.contains(".")) return current
                val nextExpr = if (segment.isEmpty()) "${base}0." else "${base}."
                val preview = CalculatorEngine.evaluatePreview(nextExpr, AngleMode.DEG) ?: ""
                WidgetCalcState(
                    expression = nextExpr,
                    result = preview,
                    isError = false,
                    justEvaluated = false
                )
            }
            else -> {
                if (key.length != 1 || !key[0].isDigit()) return current
                val nextExpr = when {
                    current.justEvaluated || current.isError -> key
                    current.expression == "0" -> key
                    else -> current.expression + key
                }
                val preview = CalculatorEngine.evaluatePreview(nextExpr, AngleMode.DEG) ?: ""
                WidgetCalcState(
                    expression = nextExpr,
                    result = preview,
                    isError = false,
                    justEvaluated = false
                )
            }
        }
    }
}

private val WidgetLightColors = lightColorScheme(
    primary = Color(0xFF1E6BFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8E4FF),
    onPrimaryContainer = Color(0xFF001A43),
    secondaryContainer = Color(0xFFE4ECF7),
    onSecondaryContainer = Color(0xFF111C2D),
    surface = Color(0xFFF6F8FC),
    surfaceVariant = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101828),
    onSurfaceVariant = Color(0xFF475467),
    error = Color(0xFFD92D20)
)

private val WidgetDarkColors = darkColorScheme(
    primary = Color(0xFF5A95FF),
    onPrimary = Color(0xFF001C48),
    primaryContainer = Color(0xFF1A325C),
    onPrimaryContainer = Color(0xFFD8E4FF),
    secondaryContainer = Color(0xFF232C3B),
    onSecondaryContainer = Color(0xFFE8EEF8),
    surface = Color(0xFF0F141C),
    surfaceVariant = Color(0xFF1B2330),
    onSurface = Color(0xFFF2F5FA),
    onSurfaceVariant = Color(0xFF98A2B3),
    error = Color(0xFFFF6B6B)
)

private val FallbackWidgetColors = ColorProviders(
    light = WidgetLightColors,
    dark = WidgetDarkColors
)

class ZxCalcGlanceWidget : GlanceAppWidget() {

    override val stateDefinition = PreferencesGlanceStateDefinition

    companion object {
        val KEY_EXPRESSION = stringPreferencesKey("widget_expression")
        val KEY_RESULT = stringPreferencesKey("widget_result")
        val KEY_ERROR = booleanPreferencesKey("widget_error")
        val KEY_JUST_EVALUATED = booleanPreferencesKey("widget_just_evaluated")
        val KEY_PARAM = ActionParameters.Key<String>("calc_key")
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val state = WidgetCalcState(
                expression = prefs[KEY_EXPRESSION] ?: "",
                result = prefs[KEY_RESULT] ?: "",
                isError = prefs[KEY_ERROR] ?: false,
                justEvaluated = prefs[KEY_JUST_EVALUATED] ?: false
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                GlanceTheme {
                    WidgetCalculatorContent(state)
                }
            } else {
                GlanceTheme(colors = FallbackWidgetColors) {
                    WidgetCalculatorContent(state)
                }
            }
        }
    }
}

@Composable
private fun WidgetCalculatorContent(state: WidgetCalcState) {
    val colors = GlanceTheme.colors
    val primaryDisplay = when {
        state.isError -> state.result
        state.justEvaluated && state.result.isNotEmpty() -> state.result
        state.expression.isNotEmpty() -> state.expression
        else -> "0"
    }
    val secondaryDisplay = when {
        state.isError -> state.expression
        state.justEvaluated -> state.expression
        state.result.isNotEmpty() -> "= ${state.result}"
        else -> "ZX CALC"
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(colors.widgetBackground)
            .cornerRadius(22.dp)
            .padding(10.dp)
    ) {
        // Display Area (tapping opens full ZX Calc app)
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(colors.surfaceVariant)
                .cornerRadius(16.dp)
                .clickable(actionStartActivity<MainActivity>())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = secondaryDisplay,
                style = TextStyle(
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    textAlign = TextAlign.End
                ),
                maxLines = 1
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = primaryDisplay,
                style = TextStyle(
                    color = if (state.isError) colors.error else colors.onSurface,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End
                ),
                maxLines = 1
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        // Keypad Grid (5 rows x 4 columns)
        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .defaultWeight()
        ) {
            WidgetKeyRow(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                WidgetCalcKey("C", colors.secondaryContainer, colors.onSecondaryContainer)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("⌫", colors.secondaryContainer, colors.onSecondaryContainer)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("%", colors.secondaryContainer, colors.onSecondaryContainer)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("÷", colors.primaryContainer, colors.onPrimaryContainer)
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            WidgetKeyRow(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                WidgetCalcKey("7", colors.surfaceVariant, colors.onSurface)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("8", colors.surfaceVariant, colors.onSurface)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("9", colors.surfaceVariant, colors.onSurface)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("×", colors.primaryContainer, colors.onPrimaryContainer)
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            WidgetKeyRow(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                WidgetCalcKey("4", colors.surfaceVariant, colors.onSurface)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("5", colors.surfaceVariant, colors.onSurface)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("6", colors.surfaceVariant, colors.onSurface)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("-", colors.primaryContainer, colors.onPrimaryContainer)
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            WidgetKeyRow(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                WidgetCalcKey("1", colors.surfaceVariant, colors.onSurface)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("2", colors.surfaceVariant, colors.onSurface)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("3", colors.surfaceVariant, colors.onSurface)
                Spacer(modifier = GlanceModifier.width(6.dp))
                WidgetCalcKey("+", colors.primaryContainer, colors.onPrimaryContainer)
            }
            Spacer(modifier = GlanceModifier.height(6.dp))
            WidgetKeyRow(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                WidgetCalcKey(
                    label = "0",
                    backgroundColor = colors.surfaceVariant,
                    textColor = colors.onSurface,
                    modifier = GlanceModifier.defaultWeight()
                )
                Spacer(modifier = GlanceModifier.width(6.dp))
                Row(
                    modifier = GlanceModifier.defaultWeight().fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WidgetCalcKey(
                        label = ".",
                        backgroundColor = colors.surfaceVariant,
                        textColor = colors.onSurface,
                        modifier = GlanceModifier.defaultWeight()
                    )
                    Spacer(modifier = GlanceModifier.width(6.dp))
                    WidgetCalcKey(
                        label = "=",
                        backgroundColor = colors.primary,
                        textColor = colors.onPrimary,
                        modifier = GlanceModifier.defaultWeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetKeyRow(
    modifier: GlanceModifier = GlanceModifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun RowScope.WidgetCalcKey(
    label: String,
    backgroundColor: ColorProvider,
    textColor: ColorProvider,
    modifier: GlanceModifier = GlanceModifier.defaultWeight()
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(backgroundColor)
            .cornerRadius(12.dp)
            .clickable(
                actionRunCallback<WidgetKeyAction>(
                    actionParametersOf(ZxCalcGlanceWidget.KEY_PARAM to label)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = textColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            ),
            maxLines = 1
        )
    }
}

class WidgetKeyAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val key = parameters[ZxCalcGlanceWidget.KEY_PARAM] ?: return
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            prefs.toMutablePreferences().apply {
                val current = WidgetCalcState(
                    expression = this[ZxCalcGlanceWidget.KEY_EXPRESSION] ?: "",
                    result = this[ZxCalcGlanceWidget.KEY_RESULT] ?: "",
                    isError = this[ZxCalcGlanceWidget.KEY_ERROR] ?: false,
                    justEvaluated = this[ZxCalcGlanceWidget.KEY_JUST_EVALUATED] ?: false
                )
                val next = WidgetCalculatorReducer.reduce(current, key)
                this[ZxCalcGlanceWidget.KEY_EXPRESSION] = next.expression
                this[ZxCalcGlanceWidget.KEY_RESULT] = next.result
                this[ZxCalcGlanceWidget.KEY_ERROR] = next.isError
                this[ZxCalcGlanceWidget.KEY_JUST_EVALUATED] = next.justEvaluated
            }
        }
        ZxCalcGlanceWidget().update(context, glanceId)
    }
}

class ZxCalcGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ZxCalcGlanceWidget()
}
