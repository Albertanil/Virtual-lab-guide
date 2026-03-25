package com.labassist.virtuallab

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class CanvasDiagramView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var experimentType = ""
    private var stepNumber = 1
    private val linePaint: Paint
    private val fillPaint: Paint
    private val textPaint: Paint
    private val accentPaint: Paint
    private val highlightPaint: Paint
    private val borderPaint: Paint

    init {
        setBackgroundColor(Color.WHITE)

        val primaryColor = context.getColor(R.color.primary)
        val textPrimaryColor = context.getColor(R.color.text_primary)
        val borderColor = context.getColor(R.color.divider)

        linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = textPrimaryColor
        }

        fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 28f
            color = textPrimaryColor
            textAlign = Paint.Align.CENTER
        }

        accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }

        highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            alpha = 60
        }

        borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = borderColor
        }
    }

    fun setDiagram(experimentType: String, stepNumber: Int) {
        this.experimentType = experimentType
        this.stepNumber = stepNumber
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Draw 1dp border (Optimized: Uses pre-initialized borderPaint)
        canvas.drawRect(1f, 1f, (width - 1).toFloat(), (height - 1).toFloat(), borderPaint)

        when (experimentType) {
            "series_circuit" -> drawSeriesCircuit(canvas)
            "titration" -> drawTitration(canvas)
            "pendulum" -> drawPendulum(canvas)
            "ohms_law" -> drawOhmsLaw(canvas)
        }
    }

    // ===================== SERIES CIRCUIT =====================
    private fun drawSeriesCircuit(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h / 2f

        // Main circuit rectangle path
        val left = w * 0.15f
        val right = w * 0.85f
        val top = h * 0.2f
        val bottom = h * 0.8f

        linePaint.color = context.getColor(R.color.primary)
        linePaint.strokeWidth = 3f

        // Draw full circuit outline
        // Top wire
        canvas.drawLine(left, top, right, top, linePaint)
        // Right wire
        canvas.drawLine(right, top, right, bottom, linePaint)
        // Bottom wire
        canvas.drawLine(left, bottom, right, bottom, linePaint)
        // Left wire
        canvas.drawLine(left, top, left, bottom, linePaint)

        // Battery on left side
        val batY = cy
        linePaint.strokeWidth = 4f
        canvas.drawLine(left - 8, batY - 18, left - 8, batY + 18, linePaint)
        linePaint.strokeWidth = 2f
        canvas.drawLine(left + 4, batY - 10, left + 4, batY + 10, linePaint)
        textPaint.textSize = 20f
        textPaint.color = context.getColor(R.color.primary)
        canvas.drawText("+", left - 14, batY - 22, textPaint)
        canvas.drawText("-", left + 6, batY + 36, textPaint)

        // Switch on top
        val swX = cx
        val swY = top
        if (stepNumber >= 5) {
            // Closed switch
            canvas.drawLine(swX - 20, swY, swX + 20, swY, linePaint)
        } else {
            // Open switch
            canvas.drawLine(swX - 20, swY, swX + 15, swY - 15, linePaint)
        }
        fillPaint.color = context.getColor(R.color.primary)
        canvas.drawCircle(swX - 20, swY, 4f, fillPaint)
        canvas.drawCircle(swX + 20, swY, 4f, fillPaint)

        // Resistor R1 on right side (upper)
        val r1Y = top + (cy - top) / 2f + top / 2f
        drawResistorSymbol(canvas, right, r1Y - 30, right, r1Y + 30, "R1")

        // Resistor R2 on bottom
        val r2X = cx
        drawResistorHorizontal(canvas, r2X - 35, bottom, r2X + 35, bottom, "R2")

        // Highlight active step element
        val highlightColor = context.getColor(R.color.completed)
        highlightPaint.color = context.getColor(R.color.primary)
        when (stepNumber) {
            1 -> {
                // Highlight all components area
                textPaint.textSize = 22f
                textPaint.color = context.getColor(R.color.text_secondary)
                canvas.drawText("Components Layout", cx, h * 0.95f, textPaint)
            }
            2 -> {
                // Highlight battery and switch connection
                accentPaint.color = highlightColor
                accentPaint.strokeWidth = 5f
                canvas.drawLine(left, top, swX - 20, top, accentPaint)
            }
            3 -> {
                // Highlight switch to R1 to R2
                accentPaint.color = highlightColor
                accentPaint.strokeWidth = 5f
                canvas.drawLine(swX + 20, top, right, top, accentPaint)
                canvas.drawLine(right, top, right, bottom, accentPaint)
            }
            4 -> {
                // Highlight completing the circuit
                accentPaint.color = highlightColor
                accentPaint.strokeWidth = 5f
                canvas.drawLine(left, bottom, right, bottom, accentPaint)
                canvas.drawLine(left, cy, left, bottom, accentPaint)
            }
            5 -> {
                // Show voltage labels
                textPaint.textSize = 18f
                textPaint.color = highlightColor
                canvas.drawText("V_total", cx, cy, textPaint)
                canvas.drawText("V_R1", right + 10, r1Y, textPaint)
                canvas.drawText("V_R2", r2X, bottom + 25, textPaint)
            }
        }
    }

    private fun drawResistorSymbol(canvas: Canvas, x: Float, y1: Float, x2: Float, y2: Float, label: String) {
        val midY = (y1 + y2) / 2f
        // Zigzag resistor
        val path = Path().apply {
            moveTo(x, y1)
            val segH = (y2 - y1) / 6f
            for (i in 0 until 3) {
                lineTo(x - 10, y1 + segH * (2 * i + 1))
                lineTo(x + 10, y1 + segH * (2 * i + 2))
            }
            lineTo(x, y2)
        }
        linePaint.strokeWidth = 2.5f
        canvas.drawPath(path, linePaint)

        textPaint.textSize = 18f
        textPaint.color = Color.parseColor("#4A1A7A")
        canvas.drawText(label, x - 30, midY + 5, textPaint)
    }

    private fun drawResistorHorizontal(canvas: Canvas, x1: Float, y: Float, x2: Float, y2: Float, label: String) {
        val midX = (x1 + x2) / 2f
        val path = Path().apply {
            moveTo(x1, y)
            val segW = (x2 - x1) / 6f
            for (i in 0 until 3) {
                lineTo(x1 + segW * (2 * i + 1), y - 10)
                lineTo(x1 + segW * (2 * i + 2), y + 10)
            }
            lineTo(x2, y)
        }
        linePaint.strokeWidth = 2.5f
        canvas.drawPath(path, linePaint)

        textPaint.textSize = 18f
        textPaint.color = Color.parseColor("#4A1A7A")
        canvas.drawText(label, midX, y - 18, textPaint)
    }

    // ===================== ACID-BASE TITRATION =====================
    private fun drawTitration(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f

        linePaint.color = context.getColor(R.color.primary)

        // Burette stand (vertical line at left)
        val standX = w * 0.3f
        linePaint.strokeWidth = 4f
        canvas.drawLine(standX, h * 0.05f, standX, h * 0.85f, linePaint)
        // Stand base
        canvas.drawLine(standX - 30, h * 0.85f, standX + 30, h * 0.85f, linePaint)

        // Burette (narrow tube)
        val buretteX = standX + 40
        val buretteTop = h * 0.08f
        val buretteBottom = h * 0.55f
        linePaint.strokeWidth = 2.5f
        canvas.drawLine(buretteX - 8, buretteTop, buretteX - 8, buretteBottom, linePaint)
        canvas.drawLine(buretteX + 8, buretteTop, buretteX + 8, buretteBottom, linePaint)
        // Top opening
        canvas.drawLine(buretteX - 12, buretteTop, buretteX + 12, buretteTop, linePaint)

        // NaOH level in burette (varies by step)
        val naohLevel = buretteTop + (buretteBottom - buretteTop) * (stepNumber * 0.15f)
        fillPaint.color = context.getColor(R.color.chemistry)
        canvas.drawRect(buretteX - 7, naohLevel, buretteX + 7, buretteBottom, fillPaint)

        // Stopcock
        val stopY = buretteBottom
        canvas.drawLine(buretteX - 15, stopY, buretteX + 15, stopY, linePaint)
        fillPaint.color = context.getColor(R.color.primary)
        canvas.drawCircle(buretteX, stopY, 5f, fillPaint)

        // Drip tip
        canvas.drawLine(buretteX, stopY, buretteX, stopY + 15, linePaint)

        // Drop falling (if step 3 or 4)
        if (stepNumber == 3 || stepNumber == 4) {
            fillPaint.color = context.getColor(R.color.chemistry)
            canvas.drawCircle(buretteX, stopY + 25, 4f, fillPaint)
        }

        // Conical flask
        val flaskX = w * 0.6f
        val flaskTop = h * 0.55f
        val flaskBottom = h * 0.85f
        val flaskWidth = 60f

        val flask = Path().apply {
            moveTo(flaskX - 8, flaskTop)
            lineTo(flaskX + 8, flaskTop)
            lineTo(flaskX + flaskWidth, flaskBottom)
            lineTo(flaskX - flaskWidth + 16, flaskBottom)
            close()
        }
        linePaint.strokeWidth = 2.5f
        canvas.drawPath(flask, linePaint)

        // Solution color in flask (changes at endpoint step 4)
        val solTop = flaskTop + (flaskBottom - flaskTop) * 0.3f
        val narrowing = (flaskWidth - 8) * 0.3f
        val solution = Path().apply {
            moveTo(flaskX - 8 + narrowing - 8, solTop)
            lineTo(flaskX + 8 - narrowing + 8, solTop)
            lineTo(flaskX + flaskWidth - 2, flaskBottom - 2)
            lineTo(flaskX - flaskWidth + 18, flaskBottom - 2)
            close()
        }

        fillPaint.color = if (stepNumber >= 4) {
            context.getColor(R.color.completed)
        } else {
            Color.parseColor("#DBEAFE") // Keeping light blue for water/dilute HCl
        }
        canvas.drawPath(solution, fillPaint)

        // Labels
        textPaint.textSize = 18f
        textPaint.color = context.getColor(R.color.primary)
        canvas.drawText("NaOH", buretteX, buretteTop - 8, textPaint)
        canvas.drawText("HCl", flaskX, flaskTop - 8, textPaint)

        // Step-specific highlights
        when (stepNumber) {
            1 -> {
                textPaint.textSize = 16f
                canvas.drawText("Initial reading", buretteX + 50, naohLevel, textPaint)
            }
            2 -> {
                textPaint.textSize = 16f
                canvas.drawText("25 mL", flaskX + 45, solTop + 20, textPaint)
                canvas.drawText("+ indicator", flaskX + 45, solTop + 38, textPaint)
            }
            4 -> {
                textPaint.textSize = 16f
                textPaint.color = context.getColor(R.color.completed)
                canvas.drawText("Pale pink!", flaskX + 50, solTop + 20, textPaint)
            }
            5 -> {
                textPaint.textSize = 16f
                canvas.drawText("Final reading", buretteX + 50, naohLevel, textPaint)
            }
            6 -> {
                textPaint.textSize = 16f
                canvas.drawText("C₁V₁ = C₂V₂", cx, h * 0.95f, textPaint)
            }
        }
    }

    // ===================== PENDULUM MOTION =====================
    private fun drawPendulum(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f

        linePaint.color = context.getColor(R.color.primary)

        // Support bar at top
        val supportY = h * 0.1f
        linePaint.strokeWidth = 5f
        canvas.drawLine(cx - 60, supportY, cx + 60, supportY, linePaint)
        // Pivot point
        fillPaint.color = context.getColor(R.color.primary)
        canvas.drawCircle(cx, supportY, 6f, fillPaint)

        // String length
        val stringLen = h * 0.55f

        // Calculate bob position based on step
        val angle: Double = when (stepNumber) {
            1 -> 0.0 // rest
            2 -> Math.toRadians(15.0) // pulled to right
            3 -> Math.toRadians(-10.0) // swinging left
            4 -> Math.toRadians(12.0) // swing right
            else -> 0.0 // rest for calculation step
        }

        val bobX = cx + (stringLen * Math.sin(angle)).toFloat()
        val bobY = supportY + (stringLen * Math.cos(angle)).toFloat()

        // Draw arc path (pendulum swing range)
        if (stepNumber >= 3) {
            accentPaint.color = context.getColor(R.color.primary)
            accentPaint.strokeWidth = 2f
            accentPaint.style = Paint.Style.STROKE
            val arcRect = RectF(
                cx - stringLen, supportY - stringLen,
                cx + stringLen, supportY + stringLen
            )
            canvas.drawArc(arcRect, 75f, 30f, false, accentPaint)
        }

        // Draw dashed rest position line
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            color = context.getColor(R.color.divider)
        }
        canvas.drawLine(cx, supportY, cx, supportY + stringLen + 20, dashPaint)

        // Draw string
        linePaint.strokeWidth = 2f
        linePaint.color = context.getColor(R.color.text_secondary)
        canvas.drawLine(cx, supportY, bobX, bobY, linePaint)

        // Draw bob
        fillPaint.color = context.getColor(R.color.primary)
        canvas.drawCircle(bobX, bobY, 18f, fillPaint)
        // Bob highlight
        fillPaint.color = Color.parseColor("#FDE68A") // Keeping gold for metallic highlight
        canvas.drawCircle(bobX - 5, bobY - 5, 6f, fillPaint)

        // Angle marker
        if (stepNumber == 2 || stepNumber == 3 || stepNumber == 4) {
            textPaint.textSize = 16f
            textPaint.color = context.getColor(R.color.primary)
            val angleText = when (stepNumber) {
                2 -> "15°"
                3 -> "θ"
                else -> "θ'"
            }
            canvas.drawText(angleText, cx + 25, supportY + 40, textPaint)
        }

        // Step labels
        textPaint.textSize = 16f
        textPaint.color = context.getColor(R.color.circuit) // Reusing amber for physics labels
        when (stepNumber) {
            1 -> canvas.drawText("L = 1m", cx + 40, supportY + stringLen / 2f, textPaint)
            4 -> canvas.drawText("T = time/20", w * 0.65f, h * 0.9f, textPaint)
            5 -> {
                canvas.drawText("T = 2π√(L/g)", cx, h * 0.92f, textPaint)
                textPaint.textSize = 14f
                canvas.drawText("g ≈ 9.8 m/s²", cx, h * 0.98f, textPaint)
            }
        }
    }

    // ===================== OHM'S LAW =====================
    private fun drawOhmsLaw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val cx = w / 2f
        val cy = h / 2f

        linePaint.color = context.getColor(R.color.primary)

        // Circuit with battery, ammeter, resistor, voltmeter
        val left = w * 0.12f
        val right = w * 0.88f
        val top = h * 0.18f
        val bottom = h * 0.78f

        linePaint.strokeWidth = 2.5f

        // Top wire
        canvas.drawLine(left, top, right, top, linePaint)
        // Right wire
        canvas.drawLine(right, top, right, bottom, linePaint)
        // Bottom wire
        canvas.drawLine(left, bottom, right, bottom, linePaint)
        // Left wire
        canvas.drawLine(left, top, left, bottom, linePaint)

        // Battery on left
        val batY = cy
        linePaint.strokeWidth = 4f
        canvas.drawLine(left - 6, batY - 16, left - 6, batY + 16, linePaint)
        linePaint.strokeWidth = 2f
        canvas.drawLine(left + 5, batY - 9, left + 5, batY + 9, linePaint)
        textPaint.textSize = 16f
        textPaint.color = context.getColor(R.color.circuit)
        canvas.drawText("V", left - 30, batY + 5, textPaint)

        // Ammeter on top (circle with A)
        val ammX = cx - 40
        val ammY = top
        linePaint.strokeWidth = 2f
        linePaint.color = context.getColor(R.color.primary)
        canvas.drawCircle(ammX, ammY, 18f, linePaint)
        textPaint.textSize = 18f
        textPaint.color = context.getColor(R.color.circuit)
        canvas.drawText("A", ammX, ammY + 6, textPaint)

        // Resistor on right side
        drawOhmsResistor(canvas, right, top + 30, right, bottom - 30)
        textPaint.textSize = 16f
        canvas.drawText("R", right + 25, cy + 5, textPaint)

        // Voltmeter in parallel (circle with V)
        val vmX = cx + 30
        val vmY = cy
        linePaint.color = context.getColor(R.color.primary)
        canvas.drawCircle(vmX, vmY, 18f, linePaint)
        textPaint.textSize = 18f
        canvas.drawText("V", vmX, vmY + 6, textPaint)
        // Parallel connection lines to resistor
        linePaint.strokeWidth = 1.5f
        canvas.drawLine(vmX + 18, vmY - 10, right, top + 35, linePaint)
        canvas.drawLine(vmX + 18, vmY + 10, right, bottom - 35, linePaint)

        // Step-specific highlights
        textPaint.textSize = 16f
        textPaint.color = context.getColor(R.color.circuit)
        when (stepNumber) {
            1 -> canvas.drawText("Circuit Setup", cx, h * 0.95f, textPaint)
            2 -> {
                // Highlight ammeter and voltmeter readings
                accentPaint.color = context.getColor(R.color.completed)
                accentPaint.strokeWidth = 3f
                accentPaint.style = Paint.Style.STROKE
                canvas.drawCircle(ammX, ammY, 22f, accentPaint)
                canvas.drawCircle(vmX, vmY, 22f, accentPaint)
                canvas.drawText("Read I & V", cx, h * 0.95f, textPaint)
            }
            3 -> {
                // Show data table hint
                canvas.drawText("Record I & V", cx - 50, h * 0.93f, textPaint)
                drawMiniTable(canvas, w * 0.1f, h * 0.85f)
            }
            4 -> {
                // Show V vs I graph axes
                drawMiniGraph(canvas, w * 0.55f, h * 0.4f, w * 0.35f, h * 0.4f)
            }
            5 -> {
                // Show R = V/I
                textPaint.textSize = 20f
                textPaint.color = context.getColor(R.color.primary)
                canvas.drawText("R = V / I", cx, h * 0.93f, textPaint)
            }
        }
    }

    private fun drawOhmsResistor(canvas: Canvas, x: Float, y1: Float, x2: Float, y2: Float) {
        val path = Path().apply {
            moveTo(x, y1)
            val segH = (y2 - y1) / 8f
            for (i in 0 until 4) {
                lineTo(x - 10, y1 + segH * (2 * i + 1))
                lineTo(x + 10, y1 + segH * (2 * i + 2))
            }
            lineTo(x, y2)
        }
        linePaint.strokeWidth = 2.5f
        linePaint.color = Color.parseColor("#4A1A7A")
        canvas.drawPath(path, linePaint)
    }

    private fun drawMiniTable(canvas: Canvas, x: Float, y: Float) {
        textPaint.textSize = 12f
        textPaint.color = Color.parseColor("#6B7280")
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("V | I", x, y, textPaint)
        canvas.drawText("2 | 0.02", x, y + 14, textPaint)
        canvas.drawText("4 | 0.04", x, y + 28, textPaint)
        textPaint.textAlign = Paint.Align.CENTER
    }

    private fun drawMiniGraph(canvas: Canvas, x: Float, y: Float, graphW: Float, graphH: Float) {
        // Axes
        linePaint.strokeWidth = 2f
        linePaint.color = Color.parseColor("#9CA3AF")
        canvas.drawLine(x, y + graphH, x, y, linePaint)
        canvas.drawLine(x, y + graphH, x + graphW, y + graphH, linePaint)

        // Straight line (V = IR)
        linePaint.color = Color.parseColor("#4A1A7A")
        linePaint.strokeWidth = 3f
        canvas.drawLine(x, y + graphH, x + graphW * 0.8f, y + graphH * 0.2f, linePaint)

        // Labels
        textPaint.textSize = 14f
        textPaint.color = Color.parseColor("#6B7280")
        canvas.drawText("V", x - 12, y + graphH / 2f, textPaint)
        canvas.drawText("I", x + graphW / 2f, y + graphH + 16, textPaint)
    }
}
