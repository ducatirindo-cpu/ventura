package com.eltungtungsahur.com

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream

/**
 * Gera e salva os PNGs do ícone em todas as densidades mipmap.
 * Chame IconGenerator.generate(context) uma vez, em debug/setup.
 * Em produção o ícone já está em res/mipmap-* (gerado por este helper).
 *
 * Densidades Android:
 *   mdpi  = 48px  (baseline)
 *   hdpi  = 72px
 *   xhdpi = 96px
 *   xxhdpi= 144px
 *   xxxhdpi=192px
 */
object IconGenerator {

    private val SIZES = mapOf(
        "mipmap-mdpi"    to 48,
        "mipmap-hdpi"    to 72,
        "mipmap-xhdpi"   to 96,
        "mipmap-xxhdpi"  to 144,
        "mipmap-xxxhdpi" to 192
    )

    fun generate(ctx: Context) {
        val resDir = File(ctx.filesDir, "generated_icons")
        resDir.mkdirs()

        SIZES.forEach { (density, size) ->
            val bmp = AppIconHelper.generate(size)
            val outDir = File(resDir, density).also { it.mkdirs() }
            val outFile = File(outDir, "ic_launcher.png")
            FileOutputStream(outFile).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            bmp.recycle()
        }
    }
}
