package elieoko.mobile.luka.valuechain

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileCard(
    person: VcPerson,
    roleLabel: String,
    viewer: ViewerMode,
    onToggleShare: (Field) -> Unit,
    onContactRequest: () -> Unit,
    modifier: Modifier = Modifier,
    requestSent: Boolean = false,
) {
    val visible = person.visibleTo(viewer)
    val shape = RoundedCornerShape(12.dp)

    Column(
        modifier.fillMaxWidth().clip(shape).background(Color.White).border(1.dp, KRed.Rose, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(KRed.Blush).border(2.dp, KRed.Deep, CircleShape),
                Alignment.Center,
            ) { Text(person.initials, color = KRed.Ink, fontWeight = FontWeight.Medium) }
            Column {
                Text(person.name, color = KRed.Ink, fontWeight = FontWeight.Medium)
                Text("Tient « $roleLabel » · ${person.zone}", color = KRed.Ink.copy(alpha = .7f), fontSize = 13.sp)
            }
        }
        HorizontalDivider(color = KRed.Rose)

        Field.values().forEach { f ->
            val text = when (viewer) {
                ViewerMode.OWNER -> person.contacts[f] ?: "—"
                ViewerMode.SAME_ZONE -> visible[f] ?: "Non partagé"
                ViewerMode.OTHER_ZONE -> "Réservé à la même zone"
            }
            val muted = viewer != ViewerMode.OWNER && visible[f] == null
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(f.label, Modifier.width(80.dp), color = KRed.Ink.copy(alpha = .7f), fontSize = 13.sp)
                Text(text, Modifier.weight(1f), color = if (muted) KRed.Ink.copy(alpha = .45f) else KRed.Ink)
                if (viewer == ViewerMode.OWNER) {
                    Checkbox(
                        checked = f in person.shared,
                        onCheckedChange = { onToggleShare(f) },
                        colors = CheckboxDefaults.colors(checkedColor = KRed.Deep),
                    )
                    Text("Partagé", color = KRed.Ink.copy(alpha = .7f), fontSize = 13.sp)
                }
            }
        }

        when (viewer) {
            ViewerMode.OWNER -> Hint("Tu choisis champ par champ ce que les membres de ta zone peuvent voir.")
            ViewerMode.OTHER_ZONE -> Hint("Ce profil n'est joignable que par les membres de la même zone.")
            ViewerMode.SAME_ZONE ->
                if (visible.isEmpty()) Hint("${person.name} n'a rien partagé pour le moment.")
                else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.weight(1f)) {
                        Hint(if (requestSent) "Demande de contact envoyée à ${person.name}." else "Tu peux contacter ${person.name} directement.")
                    }
                    Button(
                        onClick = onContactRequest,
                        enabled = !requestSent,
                        colors = ButtonDefaults.buttonColors(containerColor = KRed.Deep),
                    ) { Text(if (requestSent) "Demande envoyée" else "Contacter ${person.name}") }
                }
        }
    }
}

@Composable
private fun Hint(text: String) = Text(text, color = KRed.Ink.copy(alpha = .7f), fontSize = 13.sp)
