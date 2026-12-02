package elieoko.mobile.luka.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import elieoko.mobile.luka.domain.model.UserProfile
import elieoko.mobile.luka.presentation.theme.LukaRed
import elieoko.mobile.luka.valuechain.LukaValueChainScreen

@Composable
fun NetworkNest(
    profile: UserProfile?,
    matches: List<elieoko.mobile.luka.domain.model.NetworkMatch>,
    onOpenProfile: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    LukaValueChainScreen(
        profile = profile,
        scope = scope,
        onOpenProfile = onOpenProfile,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    )
}

@Composable
fun HomeViewSwitch(
    nest: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SwitchChip("Radar", selected = !nest, modifier = Modifier.weight(1f)) { onChange(false) }
        SwitchChip("Chaîne", selected = nest, modifier = Modifier.weight(1f)) { onChange(true) }
    }
}

@Composable
private fun SwitchChip(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(99.dp),
        color = if (selected) Color.White else Color.Transparent,
        modifier = modifier.height(36.dp).clickable(onClick = onClick),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                label,
                fontWeight = FontWeight.Bold,
                color = if (selected) LukaRed else Color.White.copy(0.88f),
            )
        }
    }
}