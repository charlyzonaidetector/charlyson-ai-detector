package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CharlyzonGold
import com.example.ui.theme.CharlyzonGoldBright
import com.example.ui.theme.DeepSpaceNavy

@Composable
fun ShareThisAppButton(
    modifier: Modifier = Modifier,
    tag: String = "share_this_app_button"
) {
    val context = LocalContext.current

    Button(
        onClick = { shareThisApp(context) },
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CharlyzonGoldBright.copy(alpha = 0.55f)),
        colors = ButtonDefaults.buttonColors(
            containerColor = CharlyzonGold,
            contentColor = DeepSpaceNavy
        )
    ) {
        Icon(
            imageVector = Icons.Default.Share,
            contentDescription = "Share This App",
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "SHARE THIS APP",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun shareThisApp(context: Context) {
    val shareMessage =
        "Check if photos, videos, messages, links, and numbers are REAL or FAKE with CHARLYZON AI SUPER DETECTOR — fast forensic AI, deepfake, and scam protection!"

    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("CHARLYZON", shareMessage))

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "CHARLYZON AI SUPER DETECTOR")
        putExtra(Intent.EXTRA_TEXT, shareMessage)
    }
    try {
        context.startActivity(Intent.createChooser(sendIntent, "Share Charlyzon"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(
            context,
            "Share message copied to clipboard.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
