package com.eltungtungsahur.com

import android.graphics.*

/**
 * Gera o bitmap do ícone da árvore em qualquer resolução.
 * Usado pelo IconGenerator.kt para salvar os PNGs em res/mipmap-*.
 * Em runtime, o AndroidManifest aponta para @mipmap/ic_launcher.
 */
object AppIconHelper {

    fun generate(size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Fundo — gradiente verde escuro → azul noturno (circular)
        val bgShader = RadialGradient(
            size * 0.5f, size * 0.5f, size * 0.6f,
            Color.parseColor("#1a3d0a"),
            Color.parseColor("#0a0a2e"),
            Shader.TileMode.CLAMP
        )
        paint.shader = bgShader
        // Cantos arredondados no ícone
        val rect = RectF(0f, 0f, size.toFloat(), size.toFloat())
        canvas.drawRoundRect(rect, size * 0.22f, size * 0.22f, paint)
        paint.shader = null

        val cx = size * 0.5f
        val groundY = size * 0.82f

        // ── Tronco ──
        val tw = size * 0.07f
        val th = size * 0.32f
        val trunkTop = groundY - th

        paint.shader = LinearGradient(
            cx - tw, 0f, cx + tw, 0f,
            Color.parseColor("#3d1f00"),
            Color.parseColor("#6b3800"),
            Shader.TileMode.CLAMP
        )
        paint.style = Paint.Style.FILL

        val trunk = Path().apply {
            moveTo(cx - tw * 1.3f, groundY)
            cubicTo(
                cx - tw, groundY - th * 0.5f,
                cx - tw * 0.6f, groundY - th * 0.8f,
                cx - tw * 0.4f, trunkTop
            )
            lineTo(cx + tw * 0.4f, trunkTop)
            cubicTo(
                cx + tw * 0.6f, groundY - th * 0.8f,
                cx + tw, groundY - th * 0.5f,
                cx + tw * 1.3f, groundY
            )
            close()
        }
        canvas.drawPath(trunk, paint)
        paint.shader = null

        // ── Copa — três elipses verdes ──
        val leafData = listOf(
            floatArrayOf(cx, trunkTop - size * 0.18f, size * 0.32f, size * 0.16f, Color.parseColor("#0d4a0d").toFloat()),
            floatArrayOf(cx - size * 0.08f, trunkTop - size * 0.1f, size * 0.22f, size * 0.12f, Color.parseColor("#1a6e1a").toFloat()),
            floatArrayOf(cx + size * 0.08f, trunkTop - size * 0.08f, size * 0.20f, size * 0.11f, Color.parseColor("#228B22").toFloat()),
            floatArrayOf(cx, trunkTop - size * 0.3f, size * 0.20f, size * 0.12f, Color.parseColor("#2eab2e").toFloat())
        )
        leafData.forEach { d ->
            paint.color = d[4].toInt()
            canvas.drawOval(d[0] - d[2], d[1] - d[3], d[0] + d[2], d[1] + d[3], paint)
        }

        // Destaque de luz
        paint.color = Color.parseColor("#55AAFFAA")
        canvas.drawOval(
            cx - size * 0.1f, trunkTop - size * 0.35f,
            cx + size * 0.06f, trunkTop - size * 0.22f,
            paint
        )

        // Chão — faixa verde na base
        paint.color = Color.parseColor("#1a3d0a")
        canvas.drawOval(
            cx - size * 0.3f, groundY - size * 0.04f,
            cx + size * 0.3f, groundY + size * 0.06f,
            paint
        )

        return bmp
    }
}
