package com.waffle245.chessmovemirror

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.min

class MainActivity : Activity() {
    private lateinit var board: ChessBoardView
    private lateinit var status: TextView
    private var flipped = false
    private var scale = 1.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(18, 20, 25)
        window.navigationBarColor = android.graphics.Color.rgb(18, 20, 25)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(16), dp(18), dp(16), dp(16))
            setBackgroundColor(android.graphics.Color.rgb(18, 20, 25))
        }
        val heading = TextView(this).apply {
            text = "ChessMoveMirror"
            textSize = 23f
            setTextColor(android.graphics.Color.WHITE)
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Tap a piece, then its destination"
            textSize = 14f
            setTextColor(android.graphics.Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(14))
        }
        board = ChessBoardView(this) { message -> status.text = message }
        val boardHolder = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            addView(board, LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            ))
        }
        val row1 = LinearLayout(this).apply { gravity = Gravity.CENTER }
        row1.addView(actionButton("Flip") { flipped = !flipped; board.flipped = flipped; board.invalidate() })
        row1.addView(actionButton("−") { scale = (scale - 0.08f).coerceAtLeast(0.68f); board.boardScale = scale; board.invalidate() })
        row1.addView(actionButton("+") { scale = (scale + 0.08f).coerceAtMost(1.0f); board.boardScale = scale; board.invalidate() })
        row1.addView(actionButton("Reset") { board.reset(); status.text = "Starting position restored" })

        root.addView(heading)
        root.addView(status)
        root.addView(boardHolder, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(row1)
        setContentView(root)
    }

    private fun actionButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = 12f
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}

private class ChessBoardView(
    context: android.content.Context,
    private val onStatus: (String) -> Unit
) : View(context) {
    private val light = android.graphics.Color.rgb(238, 238, 210)
    private val dark = android.graphics.Color.rgb(118, 150, 86)
    private val selectedColor = android.graphics.Color.rgb(246, 210, 70)
    private val pieces = arrayOf(
        charArrayOf('r','n','b','q','k','b','n','r'),
        charArrayOf('p','p','p','p','p','p','p','p'),
        charArrayOf(' ',' ',' ',' ',' ',' ',' ',' '),
        charArrayOf(' ',' ',' ',' ',' ',' ',' ',' '),
        charArrayOf(' ',' ',' ',' ',' ',' ',' ',' '),
        charArrayOf(' ',' ',' ',' ',' ',' ',' ',' '),
        charArrayOf('P','P','P','P','P','P','P','P'),
        charArrayOf('R','N','B','Q','K','B','N','R')
    )
    private val glyphs = mapOf(
        'K' to "♔", 'Q' to "♕", 'R' to "♖", 'B' to "♗", 'N' to "♘", 'P' to "♙",
        'k' to "♚", 'q' to "♛", 'r' to "♜", 'b' to "♝", 'n' to "♞", 'p' to "♟"
    )
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var selected: Pair<Int, Int>? = null
    var flipped = false
    var boardScale = 1.0f

    fun reset() {
        val start = arrayOf("rnbqkbnr", "pppppppp", "        ", "        ", "        ", "        ", "PPPPPPPP", "RNBQKBNR")
        for (r in 0..7) for (c in 0..7) pieces[r][c] = start[r][c]
        selected = null
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val side = min(width, height) * boardScale
        val left = (width - side) / 2f
        val top = (height - side) / 2f
        val cell = side / 8f
        for (screenRow in 0..7) for (screenCol in 0..7) {
            val row = if (flipped) 7 - screenRow else screenRow
            val col = if (flipped) 7 - screenCol else screenCol
            val x = left + screenCol * cell
            val y = top + screenRow * cell
            paint.color = if ((row + col) % 2 == 0) light else dark
            canvas.drawRect(x, y, x + cell, y + cell, paint)
            if (selected == Pair(row, col)) {
                paint.color = selectedColor
                paint.alpha = 150
                canvas.drawRect(x, y, x + cell, y + cell, paint)
                paint.alpha = 255
            }
            val piece = pieces[row][col]
            if (piece != ' ') {
                paint.textSize = cell * 0.78f
                paint.textAlign = Paint.Align.CENTER
                paint.color = if (piece.isUpperCase()) android.graphics.Color.WHITE else android.graphics.Color.rgb(25, 27, 31)
                paint.setShadowLayer(2f, 0f, 1f, android.graphics.Color.BLACK)
                val glyph = glyphs[piece] ?: ""
                val fm = paint.fontMetrics
                val baseline = y + cell / 2f - (fm.ascent + fm.descent) / 2f
                canvas.drawText(glyph, x + cell / 2f, baseline, paint)
                paint.clearShadowLayer()
            }
        }
    }

    override fun onTouchEvent(event: android.view.MotionEvent): Boolean {
        if (event.action != android.view.MotionEvent.ACTION_UP) return true
        val side = min(width, height) * boardScale
        val left = (width - side) / 2f
        val top = (height - side) / 2f
        val cell = side / 8f
        if (event.x < left || event.x >= left + side || event.y < top || event.y >= top + side) return true
        val screenCol = ((event.x - left) / cell).toInt().coerceIn(0, 7)
        val screenRow = ((event.y - top) / cell).toInt().coerceIn(0, 7)
        val row = if (flipped) 7 - screenRow else screenRow
        val col = if (flipped) 7 - screenCol else screenCol
        val current = selected
        if (current == null) {
            if (pieces[row][col] != ' ') {
                selected = row to col
                onStatus("Selected ${squareName(row, col)}")
            } else onStatus("Select a piece first")
        } else if (current == (row to col)) {
            selected = null
            onStatus("Selection cleared")
        } else {
            val moving = pieces[current.first][current.second]
            pieces[row][col] = moving
            pieces[current.first][current.second] = ' '
            selected = null
            onStatus("${squareName(current.first, current.second)} → ${squareName(row, col)}")
        }
        invalidate()
        return true
    }

    private fun squareName(row: Int, col: Int): String =
        "${'a' + col}${8 - row}"
}
