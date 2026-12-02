package elieoko.mobile.luka.valuechain

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

fun interface NetworkLayout {
    fun position(i: Int, n: Int, size: Size, t: Float): Offset
}

private const val CY = 0.47f

private fun ring(i: Int, n: Int, s: Size, rx: Float, ry: Float): Offset {
    val a = -PI / 2 + 2 * PI * i / n
    return Offset(
        (s.width / 2 + s.width * rx * cos(a)).toFloat(),
        (s.height * CY + s.height * ry * sin(a)).toFloat(),
    )
}

private fun lineX(i: Int, n: Int, s: Size) = s.width * (.11f + .78f * i / max(n - 1, 1))

enum class NetworkShape(
    val label: String,
    val caption: String,
    val hub: Boolean,
    val layout: NetworkLayout,
) {
    CIRCLE("Cercle", "Tout le monde à égalité autour de l'activité.", false,
        NetworkLayout { i, n, s, _ -> ring(i, n, s, .34f, .28f) }),

    CHAIN("Chaîne", "Le flux, de l'amont à l'aval.", false,
        NetworkLayout { i, n, s, _ ->
            Offset(lineX(i, n, s), s.height * CY + (if (i % 2 == 0) -1 else 1) * s.height * .12f)
        }),

    STAR("Étoile", "L'activité au centre, chacun relié à elle.", true,
        NetworkLayout { i, n, s, _ -> ring(i, n, s, .25f, .26f) }),

    CLUSTER("Grappe", "Les affinités se regroupent naturellement.", false,
        NetworkLayout { i, n, s, t ->
            val r = sqrt((i + .5) / n)
            val a = i * 2.399
            Offset(
                (s.width / 2 + s.width * .34 * r * cos(a) + 6 * sin(t * 1.3 + i * 2)).toFloat(),
                (s.height * CY + s.height * .30 * r * sin(a) + 6 * cos(t * 1.1 + i)).toFloat(),
            )
        }),

    WAVE("Vague", "Le rythme de la chaîne, maillon après maillon.", false,
        NetworkLayout { i, n, s, _ ->
            Offset(lineX(i, n, s), (s.height * CY + s.height * .2 * sin(i * 1.1)).toFloat())
        }),
}