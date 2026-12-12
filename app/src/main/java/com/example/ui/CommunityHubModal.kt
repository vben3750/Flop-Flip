package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CommunityLevelUi
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.AccentSky
import com.example.ui.theme.AccentSkyContainer
import com.example.ui.theme.BorderLight
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfaceSubtle
import com.example.viewmodel.CommunityUiState
import com.example.viewmodel.CommunityViewModel
import com.example.viewmodel.GameUiState
import com.example.viewmodel.GameViewModel

@Composable
fun CommunityHubModalCard(
    uiState: GameUiState,
    gameViewModel: GameViewModel,
    communityViewModel: CommunityViewModel
) {
    val commState by communityViewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) } // 0 Browse, 1 Publish, 2 Share Code
    var shareCodeInput by remember { mutableStateOf("") }
    var shareFeedback by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 500.dp)
            .fillMaxHeight(0.88f)
            .clickable(enabled = false) {}
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = AccentSky, modifier = Modifier.size(20.dp))
                        Text("Community Hub", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
                    }
                    Text(
                        text = commState.user?.displayName?.let { "Signed in as $it" } ?: "Upload, share & play player levels",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (commState.user != null) {
                        TextButton(
                            onClick = { communityViewModel.signOut(context) },
                            modifier = Modifier.testTag("community_sign_out_button")
                        ) {
                            Text("Sign Out", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        }
                    }
                    SecondaryActionButton(
                        text = "Close",
                        onClick = { gameViewModel.closeModals() },
                        modifier = Modifier.testTag("community_close_button")
                    )
                }
            }
            HorizontalDivider(color = SurfaceSubtle)

            // Tab Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CommunityTabPill("Cloud Hub", tab == 0, Modifier.weight(1f).testTag("comm_tab_browse")) { tab = 0 }
                CommunityTabPill("Publish", tab == 1, Modifier.weight(1f).testTag("comm_tab_publish")) { tab = 1 }
                CommunityTabPill("Share Code", tab == 2, Modifier.weight(1f).testTag("comm_tab_code")) { tab = 2 }
            }

            // Status / Error banners
            commState.statusMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(msg, style = MaterialTheme.typography.labelSmall, color = Color(0xFF047857), modifier = Modifier.padding(10.dp))
                }
            }
            commState.errorMessage?.let { err ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEF2F2),
                    border = BorderStroke(1.dp, Color(0xFFFECACA)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text(err, style = MaterialTheme.typography.labelSmall, color = Color(0xFFB91C1C), modifier = Modifier.padding(10.dp))
                }
            }

            // Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    2 -> ShareCodePane(
                        uiState = uiState,
                        gameViewModel = gameViewModel,
                        context = context,
                        codeInput = shareCodeInput,
                        onCodeInputChange = { shareCodeInput = it },
                        feedback = shareFeedback,
                        onFeedback = { shareFeedback = it }
                    )
                    else -> {
                        val user = commState.user
                        if (user == null) {
                            CommunitySignInGate(
                                isSigningIn = commState.isSigningIn,
                                onSignIn = { communityViewModel.signInWithGoogle(context) }
                            )
                        } else {
                            // Strictly keyed on user.uid so Firestore listeners start only while authenticated
                            key(user.uid) {
                                LaunchedEffect(user.uid) {
                                    communityViewModel.startFeedForUser(user.uid)
                                }
                                if (tab == 0) {
                                    CommunityFeedList(
                                        commState = commState,
                                        currentUid = user.uid,
                                        onPlay = { lvl ->
                                            communityViewModel.recordPlay(lvl.id)
                                            gameViewModel.playCommunityLevel(lvl)
                                        },
                                        onToggleLike = { lvl -> communityViewModel.toggleLike(lvl.id) },
                                        onDelete = { lvl -> communityViewModel.deleteOwnLevel(lvl.id) }
                                    )
                                } else {
                                    PublishCreatorPane(
                                        uiState = uiState,
                                        commState = commState,
                                        onOpenCreator = { gameViewModel.enterCreatorMode() },
                                        onPublish = { title, par ->
                                            communityViewModel.publishCreatorLevel(
                                                title = title,
                                                env = uiState.creatorEnv,
                                                par = par,
                                                shapes = uiState.creatorShapes,
                                                portals = uiState.creatorPortals
                                            ) {
                                                gameViewModel.recordCommunityUploadSuccess()
                                                tab = 0
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunitySignInGate(isSigningIn: Boolean, onSignIn: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(AccentSkyContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.CloudUpload, contentDescription = null, tint = AccentSky, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text("Sign In for Cloud Levels", style = MaterialTheme.typography.titleLarge, color = InkPrimary)
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Sign in with Google to upload your custom levels, browse community creations, and like your favorites. You can also use Share Codes offline in the Share Code tab.",
            style = MaterialTheme.typography.bodyMedium,
            color = InkMuted,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onSignIn,
            enabled = !isSigningIn,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("community_google_signin_button")
        ) {
            if (isSigningIn) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text("Sign in with Google", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CommunityFeedList(
    commState: CommunityUiState,
    currentUid: String,
    onPlay: (CommunityLevelUi) -> Unit,
    onToggleLike: (CommunityLevelUi) -> Unit,
    onDelete: (CommunityLevelUi) -> Unit
) {
    if (commState.isLoadingFeed && commState.levels.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AccentAmber)
        }
        return
    }
    if (commState.levels.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("No Community Levels Yet", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Be the first chef to publish a custom level in the Publish tab!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(commState.levels, key = { it.id }) { lvl ->
            val liked = lvl.id in commState.likedIds
            val isMine = lvl.authorId == currentUid
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFAFAFA),
                border = BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lvl.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "by ${lvl.authorName} • Par ${lvl.par} • ${lvl.shapes.size} pcs" +
                                    if (lvl.portals.isNotEmpty()) " • ${lvl.portals.size} portals" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                        Surface(shape = CircleShape, color = SurfaceSubtle) {
                            Text(
                                text = lvl.env.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = InkSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { onToggleLike(lvl) },
                                modifier = Modifier.size(40.dp).testTag("comm_like_${lvl.id}")
                            ) {
                                Icon(
                                    imageVector = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like level",
                                    tint = if (liked) Color(0xFFEF4444) else InkSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text("${lvl.likesCount}", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            Spacer(Modifier.width(8.dp))
                            Text("${lvl.playsCount} plays", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            if (isMine) {
                                IconButton(
                                    onClick = { onDelete(lvl) },
                                    modifier = Modifier.size(40.dp).testTag("comm_delete_${lvl.id}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete level", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Button(
                            onClick = { onPlay(lvl) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(40.dp).testTag("comm_play_${lvl.id}")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Play", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PublishCreatorPane(
    uiState: GameUiState,
    commState: CommunityUiState,
    onOpenCreator: () -> Unit,
    onPublish: (String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var par by remember { mutableIntStateOf(3) }
    val shapeCount = uiState.creatorShapes.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, BorderLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("CURRENT CREATOR CANVAS", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                Text(
                    "$shapeCount shapes • ${uiState.creatorPortals.size} portal pairs • Env: ${uiState.creatorEnv.uppercase()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                if (shapeCount == 0) {
                    Spacer(Modifier.height(6.dp))
                    SecondaryActionButton(
                        text = "Open Level Creator to Build",
                        onClick = onOpenCreator,
                        modifier = Modifier.fillMaxWidth().testTag("comm_open_creator_button")
                    )
                }
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { if (it.length <= 48) title = it },
            label = { Text("Level Title (2–48 chars)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("comm_title_input")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Target Par Flips: $par", style = MaterialTheme.typography.labelLarge, color = InkPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(2, 3, 4, 5).forEach { p ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (par == p) InkPrimary else SurfaceSubtle,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { par = p }
                    ) {
                        Text(
                            "$p",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (par == p) Color.White else InkPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        Button(
            onClick = { onPublish(title.trim(), par) },
            enabled = !commState.isPublishing && shapeCount > 0 && title.trim().length >= 2,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("comm_publish_submit_button")
        ) {
            if (commState.isPublishing) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Publish to Community Hub", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ShareCodePane(
    uiState: GameUiState,
    gameViewModel: GameViewModel,
    context: Context,
    codeInput: String,
    onCodeInputChange: (String) -> Unit,
    feedback: String?,
    onFeedback: (String?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("EXPORT YOUR CREATOR LEVEL", style = MaterialTheme.typography.labelSmall, color = AccentOrange)
                Text(
                    "Copy a portable FLOP3 share code to send to friends or play across Android and Web.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
                Button(
                    onClick = {
                        if (uiState.creatorShapes.isEmpty()) {
                            onFeedback("Draw at least 1 shape in Level Creator first.")
                        } else {
                            val code = gameViewModel.exportCreatorShareCode("Chef Creation")
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Flop & Flip Level Code", code))
                            onFeedback("Copied Share Code to clipboard!")
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = InkPrimary, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("share_copy_code_button")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy Share Code", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Text("IMPORT & PLAY A SHARE CODE", style = MaterialTheme.typography.labelSmall, color = InkMuted)
        OutlinedTextField(
            value = codeInput,
            onValueChange = onCodeInputChange,
            label = { Text("Paste FLOP3:... code") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth().testTag("share_code_input")
        )
        Button(
            onClick = {
                val ok = gameViewModel.importShareCodeAndPlay(codeInput)
                if (!ok) onFeedback("Invalid share code. Check that you copied the full FLOP3: text.")
            },
            enabled = codeInput.trim().length > 8,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_import_play_button")
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Load & Play Shared Level", style = MaterialTheme.typography.labelLarge)
        }

        feedback?.let { msg ->
            Text(msg, style = MaterialTheme.typography.labelSmall, color = AccentOrange)
        }
    }
}

@Composable
private fun CommunityTabPill(label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (active) InkPrimary else SurfaceSubtle,
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                color = if (active) Color.White else InkSecondary
            )
        }
    }
}
