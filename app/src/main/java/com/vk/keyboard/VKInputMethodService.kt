package com.vk.keyboard

import android.inputmethodservice.InputMethodService
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

/**
 * VKInputMethodService — the core IME service.
 *
 * Every key press does three things:
 *   1. Gives a light haptic "tap" (like iOS's keyboard click).
 *   2. Types locally on the phone (via InputConnection) -- VK always
 *      works as a normal Android keyboard, connected or not.
 *   3. Forwards the same key to VKConnectionManager, which sends it to
 *      the Windows PC if (and only if) a connection is active.
 */
class VKInputMethodService : InputMethodService() {

    private var isShifted = false
    private var isSymbols = false

    private lateinit var letterRows: List<LinearLayout>
    private lateinit var symbolRows: List<LinearLayout>
    private val letterButtons = mutableListOf<Button>()

    override fun onCreateInputView(): View {
        val keyboardView = layoutInflater.inflate(R.layout.keyboard_layout, null)

        letterRows = listOf(
            keyboardView.findViewById(R.id.row_numbers),
            keyboardView.findViewById(R.id.row_qwerty),
            keyboardView.findViewById(R.id.row_home),
            keyboardView.findViewById(R.id.row_bottom),
            keyboardView.findViewById(R.id.row_space)
        )

        symbolRows = listOf(
            keyboardView.findViewById(R.id.row_symbols1),
            keyboardView.findViewById(R.id.row_symbols2),
            keyboardView.findViewById(R.id.row_symbols3),
            keyboardView.findViewById(R.id.row_symbols_space)
        )

        setupLetterKeys(keyboardView)
        setupNumberKeys(keyboardView)
        setupPunctuationKeys(keyboardView)
        setupSymbolKeys(keyboardView)
        setupSpecialKeys(keyboardView)

        return keyboardView
    }

    private fun tapFeedback(view: View) {
        view.isHapticFeedbackEnabled = true
        view.performHapticFeedback(
            HapticFeedbackConstants.KEYBOARD_TAP,
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        )
    }

    private fun setupLetterKeys(view: View) {
        val letterIds = listOf(
            R.id.key_q, R.id.key_w, R.id.key_e, R.id.key_r, R.id.key_t,
            R.id.key_y, R.id.key_u, R.id.key_i, R.id.key_o, R.id.key_p,
            R.id.key_a, R.id.key_s, R.id.key_d, R.id.key_f, R.id.key_g,
            R.id.key_h, R.id.key_j, R.id.key_k, R.id.key_l,
            R.id.key_z, R.id.key_x, R.id.key_c, R.id.key_v,
            R.id.key_b, R.id.key_n, R.id.key_m
        )

        letterButtons.clear()
        for (id in letterIds) {
            val btn = view.findViewById<Button>(id)
            letterButtons.add(btn)
            btn.setOnClickListener {
                tapFeedback(it)
                val char = btn.text.toString()
                commitChar(char)
                VKConnectionManager.sendKeyEvent(char)
                if (isShifted) {
                    isShifted = false
                    updateLetterCase()
                }
            }
        }
    }

    private fun setupNumberKeys(view: View) {
        val numberIds = listOf(
            R.id.key_1, R.id.key_2, R.id.key_3, R.id.key_4, R.id.key_5,
            R.id.key_6, R.id.key_7, R.id.key_8, R.id.key_9, R.id.key_0
        )

        for (id in numberIds) {
            val btn = view.findViewById<Button>(id)
            btn.setOnClickListener {
                tapFeedback(it)
                val char = btn.text.toString()
                commitChar(char)
                VKConnectionManager.sendKeyEvent(char)
            }
        }
    }

    private fun setupPunctuationKeys(view: View) {
        val punctIds = listOf(
            R.id.key_comma, R.id.key_period,
            R.id.key_comma2, R.id.key_period2
        )

        for (id in punctIds) {
            val btn = view.findViewById<Button>(id)
            btn.setOnClickListener {
                tapFeedback(it)
                val char = btn.text.toString()
                commitChar(char)
                VKConnectionManager.sendKeyEvent(char)
            }
        }
    }

    private fun setupSymbolKeys(view: View) {
        val symbolIds = listOf(
            R.id.key_excl, R.id.key_at, R.id.key_hash, R.id.key_dollar,
            R.id.key_percent, R.id.key_caret, R.id.key_amp, R.id.key_star,
            R.id.key_lparen, R.id.key_rparen,
            R.id.key_minus, R.id.key_underscore, R.id.key_equals, R.id.key_plus,
            R.id.key_lbracket, R.id.key_rbracket, R.id.key_lbrace, R.id.key_rbrace,
            R.id.key_backslash, R.id.key_pipe,
            R.id.key_semicolon, R.id.key_colon, R.id.key_squote, R.id.key_dquote,
            R.id.key_lt, R.id.key_gt, R.id.key_slash, R.id.key_question,
            R.id.key_tilde, R.id.key_grave
        )

        for (id in symbolIds) {
            val btn = view.findViewById<Button>(id)
            btn.setOnClickListener {
                tapFeedback(it)
                val char = btn.text.toString()
                commitChar(char)
                VKConnectionManager.sendKeyEvent(char)
            }
        }
    }

    private fun setupSpecialKeys(view: View) {
        view.findViewById<Button>(R.id.key_shift).setOnClickListener {
            tapFeedback(it)
            isShifted = !isShifted
            updateLetterCase()
        }

        view.findViewById<Button>(R.id.key_backspace).setOnClickListener {
            tapFeedback(it)
            handleBackspace()
            VKConnectionManager.sendKeyEvent("backspace")
        }

        view.findViewById<Button>(R.id.key_enter).setOnClickListener {
            tapFeedback(it)
            handleEnter()
            VKConnectionManager.sendKeyEvent("enter")
        }
        view.findViewById<Button>(R.id.key_enter2).setOnClickListener {
            tapFeedback(it)
            handleEnter()
            VKConnectionManager.sendKeyEvent("enter")
        }

        view.findViewById<Button>(R.id.key_space).setOnClickListener {
            tapFeedback(it)
            commitChar(" ")
            VKConnectionManager.sendKeyEvent("space")
        }
        view.findViewById<Button>(R.id.key_space2).setOnClickListener {
            tapFeedback(it)
            commitChar(" ")
            VKConnectionManager.sendKeyEvent("space")
        }

        view.findViewById<Button>(R.id.key_symbols).setOnClickListener {
            tapFeedback(it)
            isSymbols = true
            updateKeyboardLayer()
        }

        view.findViewById<Button>(R.id.key_abc).setOnClickListener {
            tapFeedback(it)
            isSymbols = false
            updateKeyboardLayer()
        }
    }

    private fun commitChar(char: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(char, 1)
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        ic.deleteSurroundingText(1, 0)
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        val editorInfo = currentInputEditorInfo

        if (editorInfo != null) {
            val action = editorInfo.imeOptions and EditorInfo.IME_MASK_ACTION
            if (action != EditorInfo.IME_ACTION_UNSPECIFIED &&
                action != EditorInfo.IME_ACTION_NONE
            ) {
                ic.performEditorAction(action)
                return
            }
        }

        ic.commitText("\n", 1)
    }

    private fun updateLetterCase() {
        for (btn in letterButtons) {
            val text = btn.text.toString()
            btn.text = if (isShifted) text.uppercase() else text.lowercase()
        }
    }

    private fun updateKeyboardLayer() {
        val letterVisibility = if (isSymbols) View.GONE else View.VISIBLE
        val symbolVisibility = if (isSymbols) View.VISIBLE else View.GONE

        for (row in letterRows) {
            row.visibility = letterVisibility
        }
        for (row in symbolRows) {
            row.visibility = symbolVisibility
        }
    }
}
