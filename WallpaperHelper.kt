package com.eltungtungsahur.com

import android.app.WallpaperManager
import android.content.Context
import android.graphics.*

object WallpaperHelper {

    fun apply(ctx: Context) {
        try {
            val wm = WallpaperManager.getInstance(ctx)
            val w = wm.desiredMinimumWidth.takeIf { it > 0 } ?: 1080
            val h = wm.desiredMinimumHeight.takeIf { it > 0 } ?: 1920

            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)

            drawBackground(canvas, w, h)
            drawTree(canvas, w, h)
            drawText(canvas, w, h)

            wm.setBitmap(bmp)
        } catch (_: Exception) {}
    }

    private fun drawBackground(canvas: Canvas, w: Int, h: Int) {
        // Gradiente céu: azul noturno → laranja pôr do sol
        val skyShader = LinearGradient(
            0f, 0f, 0f, h * 0.75f,
            intArrayOf(
                Color.parseColor("#0a0a2e"),
                Color.parseColor("#1a1a6e"),
                Color.parseColor("#c94b0a"),
                Color.parseColor("#e8730a")
            ),
            floatArrayOf(0f, 0.4f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = skyShader }
        canvas.drawRect(0f, 0f, w.toFloat(), h * 0.75f, paint)

        // Chão — faixa de grama escura
        val groundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, h * 0.75f, 0f, h.toFloat(),
                Color.parseColor("#1a3d0a"),
                Color.parseColor("#0d1f05"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, h * 0.75f, w.toFloat(), h.toFloat(), groundPaint)

        // Lua cheia
        val moonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFF5CC")
            setShadowLayer(w * 0.04f, 0f, 0f, Color.parseColor("#FFEE88"))
        }
        canvas.drawCircle(w * 0.78f, h * 0.12f, w * 0.09f, moonPaint)

        // Halo da lua
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#33FFF5CC")
            style = Paint.Style.STROKE
            strokeWidth = w * 0.015f
        }
        canvas.drawCircle(w * 0.78f, h * 0.12f, w * 0.12f, haloPaint)

        // Estrelas
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val stars = listOf(
            0.1f to 0.05f, 0.25f to 0.08f, 0.42f to 0.03f,
            0.55f to 0.11f, 0.18f to 0.18f, 0.35f to 0.22f,
            0.62f to 0.07f, 0.08f to 0.28f, 0.48f to 0.25f,
            0.88f to 0.22f, 0.72f to 0.3f,  0.15f to 0.35f
        )
        stars.forEach { (sx, sy) ->
            canvas.drawCircle(w * sx, h * sy, w * 0.004f, starPaint)
        }
    }

    private fun drawTree(canvas: Canvas, w: Int, h: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val cx = w * 0.5f
        val groundY = h * 0.75f

        // ── Tronco ──
        val trunkW = w * 0.055f
        val trunkH = h * 0.28f
        val trunkTop = groundY - trunkH

        val trunkShader = LinearGradient(
            cx - trunkW, 0f, cx + trunkW, 0f,
            Color.parseColor("#3d1f00"),
            Color.parseColor("#6b3800"),
            Shader.TileMode.CLAMP
        )
        paint.shader = trunkShader
        paint.style = Paint.Style.FILL

        val trunkPath = Path().apply {
            moveTo(cx - trunkW * 1.4f, groundY)
            cubicTo(
                cx - trunkW * 1.2f, groundY - trunkH * 0.4f,
                cx - trunkW * 0.8f, groundY - trunkH * 0.7f,
                cx - trunkW * 0.5f, trunkTop
            )
            lineTo(cx + trunkW * 0.5f, trunkTop)
            cubicTo(
                cx + trunkW * 0.8f, groundY - trunkH * 0.7f,
                cx + trunkW * 1.2f, groundY - trunkH * 0.4f,
                cx + trunkW * 1.4f, groundY
            )
            close()
        }
        canvas.drawPath(trunkPath, paint)
        paint.shader = null

        // Raízes expostas
        paint.color = Color.parseColor("#3d1f00")
        paint.strokeWidth = w * 0.012f
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        listOf(
            Triple(cx - trunkW, groundY - h * 0.02f, cx - trunkW * 3f),
            Triple(cx + trunkW, groundY - h * 0.02f, cx + trunkW * 3f),
            Triple(cx, groundY, cx - trunkW * 1.5f)
        ).forEach { (sx, sy, ex) ->
            val rootPath = Path().apply {
                moveTo(sx, sy)
                quadTo(sx + (ex - sx) * 0.5f, groundY + h * 0.015f, ex, groundY)
            }
            canvas.drawPath(rootPath, paint)
        }
        paint.style = Paint.Style.FILL

        // ── Galhos secundários ──
        drawBranch(canvas, paint, cx, trunkTop, cx - w * 0.18f, trunkTop - h * 0.1f, w * 0.018f)
        drawBranch(canvas, paint, cx, trunkTop - h * 0.04f, cx + w * 0.22f, trunkTop - h * 0.09f, w * 0.015f)
        drawBranch(canvas, paint, cx, trunkTop - h * 0.08f, cx - w * 0.28f, trunkTop - h * 0.18f, w * 0.012f)
        drawBranch(canvas, paint, cx, trunkTop - h * 0.1f, cx + w * 0.3f, trunkTop - h * 0.2f, w * 0.012f)

        // ── Copa — camadas de folhagem ──
        val leafColors = listOf(
            Color.parseColor("#0d4a0d"),
            Color.parseColor("#1a6e1a"),
            Color.parseColor("#228B22"),
            Color.parseColor("#2eab2e")
        )
        val layers = listOf(
            floatArrayOf(cx,          trunkTop - h * 0.26f, w * 0.38f, h * 0.18f),
            floatArrayOf(cx - w * 0.1f, trunkTop - h * 0.18f, w * 0.28f, h * 0.14f),
            floatArrayOf(cx + w * 0.1f, trunkTop - h * 0.15f, w * 0.26f, h * 0.13f),
            floatArrayOf(cx,          trunkTop - h * 0.38f, w * 0.25f, h * 0.14f)
        )
        layers.forEachIndexed { i, layer ->
            val (lcx, lcy, rx, ry) = layer
            paint.color = leafColors[i]
            canvas.drawOval(lcx - rx, lcy - ry, lcx + rx, lcy + ry, paint)
        }

        // Destaque de luz nas folhas
        paint.color = Color.parseColor("#44AAFFAA")
        canvas.drawOval(
            cx - w * 0.12f, trunkTop - h * 0.42f,
            cx + w * 0.08f, trunkTop - h * 0.3f,
            paint
        )

        // Textura de tronco
        paint.color = Color.parseColor("#22000000")
        paint.strokeWidth = w * 0.006f
        paint.style = Paint.Style.STROKE
        for (line in listOf(-0.015f, 0.01f, 0.025f)) {
            canvas.drawLine(
                cx + w * line, trunkTop + h * 0.02f,
                cx + w * line * 1.3f, groundY - h * 0.01f,
                paint
            )
        }
        paint.style = Paint.Style.FILL
    }

    private operator fun FloatArray.component4() = this[3]

    private fun drawBranch(
        canvas: Canvas, paint: Paint,
        sx: Float, sy: Float,
        ex: Float, ey: Float,
        thickness: Float
    ) {
        paint.shader = LinearGradient(
            sx, sy, ex, ey,
            Color.parseColor("#4a2800"),
            Color.parseColor("#6b3800"),
            Shader.TileMode.CLAMP
        )
        paint.strokeWidth = thickness
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND

        val midX = (sx + ex) / 2 + (ey - sy) * 0.2f
        val midY = (sy + ey) / 2 - (ex - sx).coerceAtLeast(1f) * 0.15f

        val path = Path().apply {
            moveTo(sx, sy)
            quadTo(midX, midY, ex, ey)
        }
        canvas.drawPath(path, paint)
        paint.shader = null
        paint.style = Paint.Style.FILL
    }

    private fun drawText(canvas: Canvas, w: Int, h: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        paint.apply {
            color = Color.parseColor("#CC0000")
            textSize = w * 0.058f
            setShadowLayer(12f, 0f, 0f, Color.BLACK)
        }
        canvas.drawText("Hmmmmm hackeado pelo", w / 2f, h * 0.84f, paint)
        canvas.drawText("Duca amostrado", w / 2f, h * 0.895f, paint)

        paint.apply {
            color = Color.WHITE
            textSize = w * 0.032f
            setShadowLayer(6f, 0f, 0f, Color.parseColor("#CC0000"))
        }
        canvas.drawText("🌳 a árvore te vê", w / 2f, h * 0.935f, paint)
    }
}
