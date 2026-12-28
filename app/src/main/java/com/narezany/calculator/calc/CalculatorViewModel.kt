package com.narezany.calculator.calc

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Everything the screen needs, kept in a single immutable value.
 * Because it lives in a ViewModel + StateFlow, rotating the device (which
 * recreates the Activity) keeps the expression exactly as it was.
 */
data class CalculatorUiState(
    val expression: String = "",
    val preview: String = "",
    val history: String = "",
    val error: String? = null,
    val justEvaluated: Boolean = false,
    val scientific: Boolean = false,
) {
    val previewVisible: Boolean
        get() = preview.isNotEmpty() && preview != expression && error == null
}

class CalculatorViewModel(private val savedState: SavedStateHandle) : ViewModel() {

    private val _state = MutableStateFlow(restore())
    val state: StateFlow<CalculatorUiState> = _state.asStateFlow()

    init {
        persist(_state.value)
    }

    // ---------------------------------------------------------------- input

    fun onDigit(digit: Char) {
        val current = _state.value
        var expression = if (current.error != null || current.justEvaluated) "" else current.expression

        // After a closed value ( ), %, ², π, e ) start an implicit multiplication.
        // Never insert × after a digit — that would break normal number entry.
        if (needsMultiplyBeforeNumber(expression)) expression += "×"

        val number = trailingNumber(expression)
        if (number.count { it.isDigit() } >= MAX_INPUT_DIGITS) return

        expression = when (number) {
            "0" -> expression.dropLast(1) + digit
            "-0" -> expression.dropLast(1) + digit
            else -> expression + digit
        }

        commit(inputState(current, expression))
    }

    fun onDecimal() {
        val current = _state.value
        var expression = if (current.error != null || current.justEvaluated) "" else current.expression

        if (needsMultiplyBeforeNumber(expression)) expression += "×"

        val number = trailingNumber(expression)
        if (number.contains('.')) return

        expression = when {
            expression.isEmpty() -> "0."
            number.isEmpty() -> "${expression}0."
            else -> "$expression."
        }

        commit(inputState(current, expression))
    }

    fun onOperator(symbol: String) {
        val current = _state.value
        var expression = if (current.error != null) "" else current.expression

        if (expression.isEmpty()) {
            if (symbol == "-") commit(inputState(current, "-"))
            return
        }
        if (expression == "-") return

        val last = expression.last()
        expression = when {
            // Allow unary minus right after a power operator: 2^-3
            last == '^' && symbol == "-" -> if (expression.endsWith("^-")) expression else expression + "-"
            // After an opening parenthesis only a unary minus makes sense.
            last == '(' -> if (symbol == "-") expression + "-" else return
            last in OPERATORS -> expression.dropLast(1) + symbol
            last == '.' -> expression.dropLast(1) + symbol
            last == '%' || last == ')' || last == '²' || last == 'π' || last == 'e' || last.isDigit() ->
                expression + symbol
            else -> return
        }

        commit(inputState(current, expression))
    }

    fun onPercent() {
        val current = _state.value
        if (current.error != null) return

        var expression = current.expression
        val last = expression.lastOrNull() ?: return
        if (last == '%') return
        if (!(last.isDigit() || last == ')' || last == '.' || last == '²' || last == 'π' || last == 'e')) return

        if (last == '.') expression = expression.dropLast(1)
        expression += "%"

        commit(inputState(current, expression))
    }

    fun onToggleSign() {
        val current = _state.value
        if (current.error != null) {
            clear()
            return
        }

        val expression = current.expression
        if (expression.isEmpty() || expression == "-") {
            commit(inputState(current, if (expression.isEmpty()) "-" else ""))
            return
        }
        if (expression.endsWith("%") || expression.endsWith(")") ||
            expression.endsWith("²") || expression.endsWith("π") ||
            expression.endsWith("e") || expression.endsWith("(")
        ) return

        val match = LAST_NUMBER.find(expression) ?: return
        val start = match.range.first
        val before = expression.getOrNull(start - 1)
        val unaryMinus = before == '-' &&
            (start - 1 == 0 || expression[start - 2] in "+-×÷(^")

        val updated = if (unaryMinus) {
            expression.removeRange(start - 1, start)
        } else {
            expression.substring(0, start) + "-" + expression.substring(start)
        }

        commit(inputState(current, updated))
    }

    fun onBackspace() {
        val current = _state.value
        if (current.error != null) {
            clear()
            return
        }

        var expression = current.expression
        if (expression.isEmpty()) return

        val token = FUNCTION_TOKENS.firstOrNull { expression.endsWith(it) }
        expression = if (token != null) expression.dropLast(token.length) else expression.dropLast(1)
        if (expression == "-") expression = ""

        commit(inputState(current, expression))
    }

    fun onClear() = clear()

    fun onEquals() {
        val current = _state.value
        val raw = current.expression
        if (raw.isBlank() || raw == "-") return

        val cleaned = CalculatorEngine.trimIncomplete(raw)
        if (cleaned.isBlank()) return

        val (result, error) = CalculatorEngine.formatOrError(cleaned)
        if (result != null) {
            commit(
                current.copy(
                    expression = result,
                    history = "$cleaned =",
                    preview = "",
                    error = null,
                    justEvaluated = true,
                )
            )
        } else {
            commit(
                current.copy(
                    error = error ?: "Ошибка",
                    preview = "",
                    justEvaluated = false,
                )
            )
        }
    }

    // ------------------------------------------------------- scientific keys

    fun onFunction(token: String) {
        val current = _state.value
        var expression = if (current.error != null || current.justEvaluated) "" else current.expression
        if (needsImplicitMultiply(expression)) expression += "×"
        expression += token
        commit(inputState(current, expression))
    }

    fun onConstant(symbol: String) {
        val current = _state.value
        var expression = if (current.error != null || current.justEvaluated) "" else current.expression
        if (needsImplicitMultiply(expression)) expression += "×"
        expression += symbol
        commit(inputState(current, expression))
    }

    fun onOpenParen() {
        val current = _state.value
        var expression = if (current.error != null || current.justEvaluated) "" else current.expression
        if (needsImplicitMultiply(expression)) expression += "×"
        expression += "("
        commit(inputState(current, expression))
    }

    fun onCloseParen() {
        val current = _state.value
        if (current.error != null || current.justEvaluated) return
        val expression = current.expression
        if (expression.isEmpty()) return
        val opens = expression.count { it == '(' }
        val closes = expression.count { it == ')' }
        if (closes >= opens) return
        val last = expression.last()
        if (!(last.isDigit() || last == ')' || last == '%' || last == '²' || last == 'π' || last == 'e')) return
        commit(inputState(current, expression + ")"))
    }

    fun onSquare() {
        val current = _state.value
        if (current.error != null) return
        val expression = current.expression
        val last = expression.lastOrNull() ?: return
        if (!(last.isDigit() || last == ')' || last == '%' || last == '²' || last == 'π' || last == 'e')) return
        commit(inputState(current, expression + "²"))
    }

    fun onToggleScientific() {
        val current = _state.value
        val next = current.copy(scientific = !current.scientific)
        _state.value = next
        persist(next)
    }

    // -------------------------------------------------------------- helpers

    private fun clear() {
        commit(CalculatorUiState(scientific = _state.value.scientific))
    }

    private fun inputState(current: CalculatorUiState, expression: String): CalculatorUiState =
        current.copy(
            expression = expression,
            preview = "",
            error = null,
            justEvaluated = false,
        )

    /** Implicit multiply before functions/constants/parens: 2sin(, 2π, 2( . */
    private fun needsImplicitMultiply(expression: String): Boolean {
        val last = expression.lastOrNull() ?: return false
        return last.isDigit() || last == ')' || last == '%' || last == '²' ||
            last == 'π' || last == 'e'
    }

    /** Implicit multiply before a new number/decimal: )2, %2, ²2, π2, e2 — but NOT digit2. */
    private fun needsMultiplyBeforeNumber(expression: String): Boolean {
        val last = expression.lastOrNull() ?: return false
        return last == ')' || last == '%' || last == '²' || last == 'π' || last == 'e'
    }

    private fun commit(state: CalculatorUiState) {
        val next = state.withPreview().let {
            if (it.expression.length > MAX_EXPRESSION_LENGTH) {
                it.copy(expression = it.expression.take(MAX_EXPRESSION_LENGTH)).withPreview()
            } else {
                it
            }
        }
        _state.value = next
        persist(next)
    }

    private fun CalculatorUiState.withPreview(): CalculatorUiState {
        val base = CalculatorEngine.trimIncomplete(expression)
        val interesting = expression.any {
            it in OPERATORS || it == '%' || it == '²' || it == 'π' || it == 'e' ||
                it == '(' || it == ')'
        } || FUNCTIONS.any { expression.contains(it) }
        val preview = if (base.isBlank() || !interesting || justEvaluated) {
            ""
        } else {
            val (value, _) = CalculatorEngine.formatOrError(base)
            value.orEmpty()
        }
        return copy(preview = preview)
    }

    private fun persist(state: CalculatorUiState) {
        savedState[KEY_EXPRESSION] = state.expression
        savedState[KEY_HISTORY] = state.history
        savedState[KEY_SCIENTIFIC] = state.scientific
    }

    private fun restore(): CalculatorUiState {
        val expression = savedState.get<String>(KEY_EXPRESSION).orEmpty()
        val history = savedState.get<String>(KEY_HISTORY).orEmpty()
        val scientific = savedState.get<Boolean>(KEY_SCIENTIFIC) ?: false
        return CalculatorUiState(
            expression = expression,
            history = history,
            scientific = scientific,
        ).withPreview()
    }

    /** Last typed number (may contain a dot), or an empty string. */
    private fun trailingNumber(expression: String): String {
        val match = TRAILING_NUMBER.find(expression) ?: return ""
        return match.value
    }

    companion object {
        private const val KEY_EXPRESSION = "calculator_expression"
        private const val KEY_HISTORY = "calculator_history"
        private const val KEY_SCIENTIFIC = "calculator_scientific"
        private const val MAX_INPUT_DIGITS = 15
        private const val MAX_EXPRESSION_LENGTH = 200

        private val OPERATORS = setOf('+', '-', '×', '÷', '^')
        private val FUNCTIONS = listOf("sin(", "cos(", "tan(", "ln(", "log(", "√(")
        private val FUNCTION_TOKENS = FUNCTIONS
        private val LAST_NUMBER = Regex("""\d+(?:\.\d*)?$""")
        private val TRAILING_NUMBER = Regex("""-?\d*\.?\d*$""")
    }
}
