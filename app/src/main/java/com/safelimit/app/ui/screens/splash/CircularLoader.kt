import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.safelimit.app.ui.theme.AppTheme

@Composable
fun SafeLimitLoader(modifier: Modifier = Modifier) {
    CircularProgressIndicator(
        modifier = modifier.size(64.dp), // Розмір згідно з логікою прелоадера
        color = AppTheme.colors.primaryAccent, // Колір #17D96E
        trackColor = AppTheme.colors.surface, // Фон треку #23282C
        strokeWidth = 4.dp,
        strokeCap = StrokeCap.Round // Робить кінці лінії закругленими для кращого вигляду
    )
}