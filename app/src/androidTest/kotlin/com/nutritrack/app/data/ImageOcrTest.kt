package com.nutritrack.app.data

import android.graphics.BitmapFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ImageOcrTest {

    @Test
    fun testOcrOnScreenshot() {
        val testContext = InstrumentationRegistry.getInstrumentation().context
        val inputStream = testContext.assets.open("continente_portugal_label.png")
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        if (bitmap == null) throw AssertionError("Bitmap could not be decoded")

        val inputImage = InputImage.fromBitmap(bitmap, 0)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val result = Tasks.await(recognizer.process(inputImage))

        println("=== ML KIT RAW TEXT ===")
        println(result.text)
        println("=== ML KIT BLOCKS & LINES ===")
        for ((bIdx, block) in result.textBlocks.withIndex()) {
            println("Block $bIdx: [${block.boundingBox}] '${block.text.replace("\n", " | ")}'")
            for (line in block.lines) {
                println("   Line: [${line.boundingBox}] '${line.text}'")
            }
        }

        val parsed = NutritionLabelOcrParser.parseVisionText(result)
        println("PARSED RESULT FROM ACTUAL CONTINENTE SCREENSHOT:")
        println("Name: ${parsed.suggestedName}")
        println("Calories: ${parsed.calories}")
        println("Fat: ${parsed.fatGrams} (Sat: ${parsed.saturatedFatGrams})")
        println("Carbs: ${parsed.carbsGrams} (Sugars: ${parsed.sugarsGrams})")
        println("Protein: ${parsed.proteinGrams}")
        println("Sodium: ${parsed.sodiumMg} mg")

        assertEquals(273, parsed.calories)
        assertEquals(3.0, parsed.fatGrams, 0.01)
        assertEquals(2.4, parsed.saturatedFatGrams, 0.01)
        assertEquals(50.6, parsed.carbsGrams, 0.01)
        assertEquals(2.0, parsed.sugarsGrams, 0.01)
        assertEquals(9.3, parsed.proteinGrams, 0.01)
        assertEquals(393.4, parsed.sodiumMg, 1.0)
    }
}
