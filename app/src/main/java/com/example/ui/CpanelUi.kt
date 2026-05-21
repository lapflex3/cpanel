package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.cpanel.*
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

// Retro terminal lines styling
val TerminalGreen = Color(0xFF10B981) // Emerald-500 from HTML design
val ServerDarkNavy = Color(0xFF1A1C1E) // Slate base from HTML design
val CardSlate = Color(0xFF2D2E33) // bg-[#2D2E33] from HTML design
val LightGridLine = Color(0xFF44474F) // border-[#44474F] from HTML design
val AccentCyan = Color(0xFFD0BCFF) // Accent violet text-[#D0BCFF] from HTML design
val GradientTealBlue = Brush.verticalGradient(listOf(Color(0xFF1A1C1E), Color(0xFF1A1C1E)))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CpanelAppContent(viewModel: CPanelViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val allFiles by viewModel.allFiles.collectAsStateWithLifecycle()
    val allWebSites by viewModel.allWebSites.collectAsStateWithLifecycle()
    val allDatabases by viewModel.allDatabases.collectAsStateWithLifecycle()
    val allDbUsers by viewModel.allDbUsers.collectAsStateWithLifecycle()
    val allEmails by viewModel.allEmails.collectAsStateWithLifecycle()
    val allMailMessages by viewModel.allMailMessages.collectAsStateWithLifecycle()
    val allDomains by viewModel.allDomains.collectAsStateWithLifecycle()
    val allDnsRecords by viewModel.allDnsRecords.collectAsStateWithLifecycle()
    val allDeployProjects by viewModel.allDeployProjects.collectAsStateWithLifecycle()
    val allFirewallRules by viewModel.allFirewallRules.collectAsStateWithLifecycle()

    // Server metrics
    val cpu by viewModel.serverCpu.collectAsStateWithLifecycle()
    val ram by viewModel.serverRam.collectAsStateWithLifecycle()
    val bandwidth by viewModel.serverBandwidth.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ServerDarkNavy,
                    titleContentColor = Color.White
                ),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ADMIN PANEL",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = Color(0xFF919196)
                            )
                            Text(
                                "cPanel Admin Pro",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = AccentCyan
                            )
                        }
                        
                        // High Density circular avatar & pulse
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "CPU: ${cpu.roundToInt()}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF35343A))
                                    .border(1.dp, Color(0xFF49454F), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (cpu > 80f) Brush.verticalGradient(listOf(Color.Red, Color(0xFF7F1D1D)))
                                            else Brush.verticalGradient(listOf(Color(0xFFD0BCFF), Color(0xFF381E72)))
                                        )
                                )
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF211F26),
                tonalElevation = 0.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .drawBehind {
                        drawLine(
                            color = Color(0xFF44474F),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
            ) {
                val screens = listOf(
                    Triple(CPanelScreen.DASHBOARD, "Server", Icons.Default.Home),
                    Triple(CPanelScreen.FILE_MANAGER, "Files", Icons.Default.Folder),
                    Triple(CPanelScreen.WEBSITE_BUILDER, "Builder", Icons.Default.Build),
                    Triple(CPanelScreen.DATABASES, "Databases", Icons.Default.Storage),
                    Triple(CPanelScreen.EMAIL, "Email", Icons.Default.Email),
                    Triple(CPanelScreen.DNS, "DNS", Icons.Default.Language),
                    Triple(CPanelScreen.DEPLOY, "Deploy", Icons.Default.Send),
                    Triple(CPanelScreen.SECURITY, "Security", Icons.Default.Shield)
                )

                screens.forEach { (screen, label, icon) ->
                    val isSelected = currentScreen == screen
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.navigateTo(screen) },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) AccentCyan else Color(0xFF919196)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isSelected) AccentCyan else Color(0xFF919196)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFF381E72),
                            selectedIconColor = AccentCyan,
                            unselectedIconColor = Color(0xFF919196),
                            selectedTextColor = AccentCyan,
                            unselectedTextColor = Color(0xFF919196)
                        ),
                        modifier = Modifier.testTag("nav_item_${label.lowercase(Locale.ROOT)}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(GradientTealBlue)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "screen_navigation"
            ) { screen ->
                when (screen) {
                    CPanelScreen.DASHBOARD -> DashboardScreen(
                        cpu = cpu,
                        ram = ram,
                        bandwidth = bandwidth,
                        allFiles = allFiles,
                        allWebSites = allWebSites,
                        allDatabases = allDatabases,
                        allEmails = allEmails,
                        viewModel = viewModel
                    )
                    CPanelScreen.FILE_MANAGER -> FileManagerScreen(
                        allFiles = allFiles,
                        viewModel = viewModel
                    )
                    CPanelScreen.WEBSITE_BUILDER -> WebsiteBuilderScreen(
                        allDomains = allDomains,
                        allWebSites = allWebSites,
                        viewModel = viewModel
                    )
                    CPanelScreen.DATABASES -> DatabaseScreen(
                        allDatabases = allDatabases,
                        allDbUsers = allDbUsers,
                        viewModel = viewModel
                    )
                    CPanelScreen.EMAIL -> EmailManagerScreen(
                        allEmails = allEmails,
                        allMailMessages = allMailMessages,
                        allDomains = allDomains,
                        viewModel = viewModel
                    )
                    CPanelScreen.DNS -> DnsManagerScreen(
                        allDomains = allDomains,
                        allDnsRecords = allDnsRecords,
                        viewModel = viewModel
                    )
                    CPanelScreen.DEPLOY -> GitDeployScreen(
                        allDeployProjects = allDeployProjects,
                        allDomains = allDomains,
                        viewModel = viewModel
                    )
                    CPanelScreen.SECURITY -> SecurityManagerScreen(
                        allFirewallRules = allFirewallRules,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

// ----------------------------------------------------
// 1. DASHBOARD SCREEN (STATUS SERVER & CEPAT AKSI)
// ----------------------------------------------------
@Composable
fun DashboardScreen(
    cpu: Float,
    ram: Float,
    bandwidth: Float,
    allFiles: List<CPanelFile>,
    allWebSites: List<CPanelWebSite>,
    allDatabases: List<CPanelSqlDatabase>,
    allEmails: List<CPanelEmail>,
    viewModel: CPanelViewModel
) {
    var selectedShellCommand by remember { mutableStateOf<String?>(null) }
    var terminalOutput by remember { mutableStateOf("") }
    var sshTypingEffect by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming & Quick Summary
        Text(
            text = "Selamat Datang, Admin",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Pelayan berasaskan Cloud-VPS anda sedang beroperasi dengan sihat.",
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // HIGH DENSITY METRICS GRID (3 columns: CPU, RAM, DISK)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // CPU Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                border = BorderStroke(1.dp, LightGridLine),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "CPU",
                        color = Color(0xFFC4C6D0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${String.format(Locale.ROOT, "%.1f", cpu)}%",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { cpu / 100f },
                        color = AccentCyan,
                        trackColor = LightGridLine,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxWidth().height(4.dp)
                    )
                }
            }

            // RAM Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                border = BorderStroke(1.dp, LightGridLine),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "RAM",
                        color = Color(0xFFC4C6D0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val ramGb = (ram * 8.0f / 100.0f) // assume 8GB total
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format(Locale.ROOT, "%.1f", ramGb),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan
                        )
                        Text(
                            text = "GB",
                            fontSize = 10.sp,
                            color = Color(0xFFC4C6D0),
                            modifier = Modifier.padding(bottom = 2.dp, start = 1.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { ram / 100f },
                        color = AccentCyan,
                        trackColor = LightGridLine,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxWidth().height(4.dp)
                    )
                }
            }

            // DISK Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                border = BorderStroke(1.dp, LightGridLine),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Text(
                        text = "DISK",
                        color = Color(0xFFC4C6D0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val percentDisk = (allFiles.size + allDatabases.size * 2).coerceIn(1, 100)
                    Text(
                        text = "$percentDisk%",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentCyan
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { percentDisk / 100f },
                        color = AccentCyan,
                        trackColor = LightGridLine,
                        strokeCap = StrokeCap.Round,
                        modifier = Modifier.fillMaxWidth().height(4.dp)
                    )
                }
            }
        }

        // High Density network bandwidth band card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSlate),
            border = BorderStroke(1.dp, LightGridLine),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Tabel Trafik:", fontSize = 11.sp, color = Color(0xFFC4C6D0), fontWeight = FontWeight.Bold)
                Text("${String.format(Locale.ROOT, "%.1f", bandwidth)} Mbps", color = TerminalGreen, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                LinearProgressIndicator(
                    progress = { (bandwidth / 100f).coerceIn(0f, 1f) },
                    color = TerminalGreen,
                    trackColor = LightGridLine,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier.weight(1f).height(4.dp)
                )
            }
        }

        // AKSI CEPAT (QUICK ACTIONS)
        Text(
            text = "Aksi Segera (Quick Actions)",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Files
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFEADDFF),
                    contentColor = Color(0xFF21005D)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .testTag("quick_btn_files")
                    .clickable { viewModel.navigateTo(CPanelScreen.FILE_MANAGER) }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Folder, "Files", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("FILES", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            // 2. DB
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF35343A)),
                border = BorderStroke(1.dp, Color(0xFF44474F)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .testTag("quick_btn_db")
                    .clickable { viewModel.navigateTo(CPanelScreen.DATABASES) }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Storage, "DB", tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("DB", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // 3. DNS
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF35343A)),
                border = BorderStroke(1.dp, Color(0xFF44474F)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .testTag("quick_btn_dns")
                    .clickable { viewModel.navigateTo(CPanelScreen.DNS) }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Language, "DNS", tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("DNS", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // 4. Web
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF35343A)),
                border = BorderStroke(1.dp, Color(0xFF44474F)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .testTag("quick_btn_builder")
                    .clickable { viewModel.navigateTo(CPanelScreen.WEBSITE_BUILDER) }
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Build, "Builder", tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("WEB", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // DYNAMIC THRESHOLD ALERTS FROM ROOM LAYOUT
        val mConfig by viewModel.monitoringConfig.collectAsStateWithLifecycle()
        val cLimit = mConfig?.cpuThreshold ?: 80
        val rLimit = mConfig?.ramThreshold ?: 85
        val limitExceeded = (cpu.roundToInt() > cLimit) || (ram.roundToInt() > rLimit)

        if (limitExceeded) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF7F1D1D)),
                border = BorderStroke(1.dp, Color.Red),
                modifier = Modifier.fillMaxWidth().testTag("telemetry_alert_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Warning, contentDescription = "Siren Alert", tint = Color.White)
                    Column {
                        Text("AMARAN MELEBIHI THRESHOLD TELEMETRI", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        val msg = if (cpu.roundToInt() > cLimit) {
                            "Status CPU Semasa (${cpu.roundToInt()}%) telah melebihi had konfigurasi anda (${cLimit}%)."
                        } else {
                            "Status RAM Semasa (${ram.roundToInt()}%) telah melebihi had konfigurasi anda (${rLimit}%)."
                        }
                        Text("$msg Isyarat amaran kecemasan telah pun dihantar ke sasaran emel: ${mConfig?.notificationEmail ?: "admin"}", color = Color.LightGray, fontSize = 10.sp)
                    }
                }
            }
        }

        // TOOL TABS NAVIGATION
        Text(
            text = "Kawalan & Sistem Pengurusan",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        var activeTab by remember { mutableStateOf(0) }
        
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf(
                Triple("Konsol SSH", Icons.Default.Code, "tab_ssh"),
                Triple("Pengguna & Peranan", Icons.Default.Person, "tab_users"),
                Triple("Sistem Pemantauan", Icons.Default.Notifications, "tab_monitor"),
                Triple("Kad & Bayaran CIMB/TNG", Icons.Default.CreditCard, "tab_billing")
            )
            tabs.forEachIndexed { index, (title, icon, tag) ->
                val isSelected = activeTab == index
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) AccentCyan else CardSlate)
                        .border(1.dp, if (isSelected) AccentCyan else LightGridLine, RoundedCornerShape(12.dp))
                        .clickable { activeTab = index }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag(tag)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (isSelected) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = title,
                            color = if (isSelected) Color.Black else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // TAB EXECUTIONS
        when (activeTab) {
            0 -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ServerDarkNavy),
                    border = BorderStroke(1.dp, LightGridLine),
                    modifier = Modifier.fillMaxWidth().height(260.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Jalankan arahan:", color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(end = 4.dp))
                            
                            val commands = listOf("df -h", "nginx -t", "top -n 1", "php -v")
                            commands.forEach { command ->
                                Box(
                                    modifier = Modifier
                                        .background(if (selectedShellCommand == command) AccentCyan else LightGridLine, RoundedCornerShape(4.dp))
                                        .clickable {
                                            selectedShellCommand = command
                                            terminalOutput = "root@vps-alpine:~# $command\n"
                                            sshTypingEffect = true
                                            terminalOutput += when (command) {
                                                "df -h" -> """
                                                    Filesystem      Size  Used Avail Use% Mounted on
                                                    /dev/sda1       100G   24G   76G  24% /
                                                    tmpfs           4.0G     0  4.0G   0% /dev/shm
                                                    /dev/sdb2       500G  120G  380G  24% /public_html
                                                """.trimIndent()
                                                "nginx -t" -> """
                                                    nginx: the configuration file /etc/nginx/nginx.conf syntax is ok
                                                    nginx: configuration file /etc/nginx/nginx.conf test is successful
                                                """.trimIndent()
                                                "top -n 1" -> """
                                                    Mem: 3824056K used, 4124952K free, 124952K buffers
                                                    CPU: ${cpu.roundToInt()}% usr, 4% sys, 0% nic, 94% idle
                                                    PID  PPID USER     STAT   VSZ %VSZ CPU% COMMAND
                                                    1202    1 root     S     415M  4.2%  1.2% nginx: worker process
                                                    1204    1 mysql    S     820M  8.4%  0.8% mysqld
                                                    2514 1200 analytics S    214M  2.1%  0.0% php-fpm
                                                """.trimIndent()
                                                else -> """
                                                    PHP 8.2.14 (cli) (built: Dec  1 2023 15:44:11) (NTS)
                                                    Copyright (c) The PHP Group
                                                    Zend Engine v4.2.14, Copyright (c) Zend Technologies
                                                        with Zend OPcache v8.2.14, Copyright (c) Zend Technologies
                                                """.trimIndent()
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(command, color = if (selectedShellCommand == command) Color.Black else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        HorizontalDivider(color = LightGridLine, modifier = Modifier.padding(vertical = 8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f)
                                .background(Color.Black, RoundedCornerShape(4.dp))
                                .padding(8.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text(
                                text = if (terminalOutput.isEmpty()) "Sila pilih satu command di atas untuk melihat status kernel pelayan." else terminalOutput,
                                color = TerminalGreen,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
            1 -> {
                val allCpanelUsers by viewModel.allCPanelUsers.collectAsStateWithLifecycle()
                var showAddUserForm by remember { mutableStateOf(false) }
                var inputUser by remember { mutableStateOf("") }
                var inputEmailByAdmin by remember { mutableStateOf("") }
                var selectedRoleInput by remember { mutableStateOf("Webmaster") }
                val allPrivilegeOptions = listOf(
                    Pair("Urus Fail", "read_files"),
                    Pair("Edit Fail", "edit_files"),
                    Pair("Urus DB", "manage_db"),
                    Pair("Urus DNS", "create_dns"),
                    Pair("Urus SSL", "manage_ssl"),
                    Pair("Git Deploy", "git_deploy"),
                    Pair("Akses Penuh", "full_access")
                )
                var permsSelected by remember { mutableStateOf(setOf("read_files", "edit_files")) }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Senarai Pengguna & Kebenaran", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { showAddUserForm = !showAddUserForm },
                            colors = ButtonDefaults.buttonColors(containerColor = if (showAddUserForm) Color.Gray else AccentCyan),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(32.dp).testTag("btn_toggle_add_user")
                        ) {
                            Text(if (showAddUserForm) "Tutup" else "Tambah", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (showAddUserForm) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlate),
                            border = BorderStroke(1.dp, LightGridLine),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Bina Pengguna & Peranan Baru", color = AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                
                                OutlinedTextField(
                                    value = inputUser,
                                    onValueChange = { inputUser = it },
                                    label = { Text("Nama Pengguna (Username)") },
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentCyan,
                                        unfocusedBorderColor = LightGridLine,
                                        focusedLabelColor = AccentCyan,
                                        unfocusedLabelColor = Color.Gray
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("input_username")
                                )

                                OutlinedTextField(
                                    value = inputEmailByAdmin,
                                    onValueChange = { inputEmailByAdmin = it },
                                    label = { Text("Email Pengguna") },
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentCyan,
                                        unfocusedBorderColor = LightGridLine,
                                        focusedLabelColor = AccentCyan,
                                        unfocusedLabelColor = Color.Gray
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("input_email")
                                )

                                Text("Pilih Peranan (Role):", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val roles = listOf("Admin", "Webmaster", "Database Manager", "Guest")
                                    roles.forEach { role ->
                                        val isSelected = selectedRoleInput == role
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) Color(0xFF6750A4) else Color(0xFF35343A))
                                                .clickable { 
                                                    selectedRoleInput = role
                                                    permsSelected = when (role) {
                                                        "Admin" -> setOf("read_files", "edit_files", "manage_db", "create_dns", "manage_ssl", "git_deploy", "full_access")
                                                        "Webmaster" -> setOf("read_files", "edit_files", "manage_ssl", "git_deploy")
                                                        "Database Manager" -> setOf("read_files", "manage_db")
                                                        else -> setOf("read_files")
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .testTag("role_select_$role")
                                        ) {
                                            Text(role, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                Text("Kebenaran Sistem (Permissions):", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    allPrivilegeOptions.forEach { (lbl, key) ->
                                        val isChecked = permsSelected.contains(key)
                                        FilterChip(
                                            selected = isChecked,
                                            onClick = {
                                                permsSelected = if (isChecked) permsSelected - key else permsSelected + key
                                            },
                                            label = { Text(lbl, fontSize = 9.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AccentCyan,
                                                selectedLabelColor = Color.Black,
                                                containerColor = Color(0xFF35343A),
                                                labelColor = Color.White
                                            ),
                                            modifier = Modifier.testTag("perm_chip_$key")
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (inputUser.isNotBlank() && inputEmailByAdmin.isNotBlank()) {
                                            viewModel.createUser(
                                                username = inputUser.trim(),
                                                email = inputEmailByAdmin.trim(),
                                                role = selectedRoleInput,
                                                privileges = permsSelected.toList()
                                            )
                                            inputUser = ""
                                            inputEmailByAdmin = ""
                                            permsSelected = setOf("read_files", "edit_files")
                                            showAddUserForm = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                                    modifier = Modifier.fillMaxWidth().height(40.dp).testTag("btn_save_new_user")
                                ) {
                                    Text("Simpan & Buka Akses Pengguna", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    allCpanelUsers.forEach { user ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlate),
                            border = BorderStroke(1.dp, LightGridLine),
                            modifier = Modifier.fillMaxWidth().testTag("user_card_${user.username}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier.size(8.dp).clip(CircleShape).background(TerminalGreen)
                                        )
                                        Text(user.username, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                when (user.role) {
                                                    "Admin" -> Color(0xFFC52B27)
                                                    "Webmaster" -> Color(0xFF005FAF)
                                                    "Database Manager" -> Color(0xFF8F4E00)
                                                    else -> Color(0xFF49454F)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(user.role.uppercase(), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Text(user.email, color = Color.White.copy(0.6f), fontSize = 11.sp, modifier = Modifier.padding(vertical = 4.dp))
                                
                                val privList = user.privilegesJson.split(",").filter { it.isNotBlank() }
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp).horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    privList.forEach { priv ->
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF35343A), RoundedCornerShape(4.dp))
                                                .border(0.5.dp, Color.Gray, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(priv, color = Color.LightGray, fontSize = 8.sp)
                                        }
                                    }
                                }

                                HorizontalDivider(color = LightGridLine, modifier = Modifier.padding(vertical = 8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Lock, null, tint = Color.Gray, modifier = Modifier.size(11.dp))
                                        Text("Akses: ${privList.size} Kebenaran", color = Color.Gray, fontSize = 10.sp)
                                    }

                                    if (user.username != "razif_admin") {
                                        IconButton(
                                            onClick = { viewModel.deleteUser(user.id) },
                                            modifier = Modifier.size(24.dp).testTag("btn_delete_user_${user.username}")
                                        ) {
                                            Icon(Icons.Default.Delete, "Padam Pengguna", tint = Color(0xFFF2B8B5), modifier = Modifier.size(16.dp))
                                        }
                                    } else {
                                        Text("Sistem Utama", color = AccentCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                val configEntity by viewModel.monitoringConfig.collectAsStateWithLifecycle()
                var cpuLimitInput by remember { mutableStateOf(80f) }
                var ramLimitInput by remember { mutableStateOf(85f) }
                var targetMail by remember { mutableStateOf("laptoprazif@gmail.com") }
                var chWebmail by remember { mutableStateOf(true) }
                var chTelegram by remember { mutableStateOf(false) }
                var chSms by remember { mutableStateOf(false) }
                var showTestFinishedBanner by remember { mutableStateOf(false) }

                LaunchedEffect(configEntity) {
                    if (configEntity != null) {
                        cpuLimitInput = configEntity!!.cpuThreshold.toFloat()
                        ramLimitInput = configEntity!!.ramThreshold.toFloat()
                        targetMail = configEntity!!.notificationEmail
                        chWebmail = configEntity!!.channelWebmail
                        chTelegram = configEntity!!.channelTelegram
                        chSms = configEntity!!.channelSms
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Metrik Status & Perkhidmatan Pelayan", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        border = BorderStroke(1.dp, LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TerminalGreen))
                                    Text("Nginx Reverse Proxy Proxy Server", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("Beroperasi (200 OK)", color = TerminalGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TerminalGreen))
                                    Text("MariaDB MySQL Enterprise Engine", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("Port 3306 (UP)", color = TerminalGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TerminalGreen))
                                    Text("Core PHP-FPM Socket Provider", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Text("Socket Unix (UP)", color = TerminalGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }

                    Text("Konfigurasi Had Bahaya (Warning Thresholds)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        border = BorderStroke(1.dp, LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Had Amaran Bahaya CPU", color = Color.White, fontSize = 11.sp)
                                Text("${cpuLimitInput.roundToInt()}%", color = AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = cpuLimitInput,
                                onValueChange = { cpuLimitInput = it },
                                valueRange = 10f..100f,
                                colors = SliderDefaults.colors(thumbColor = AccentCyan, activeTrackColor = AccentCyan),
                                modifier = Modifier.testTag("slider_cpu_threshold")
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Had Amaran Bahaya RAM", color = Color.White, fontSize = 11.sp)
                                Text("${ramLimitInput.roundToInt()}%", color = AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Slider(
                                value = ramLimitInput,
                                onValueChange = { ramLimitInput = it },
                                valueRange = 10f..100f,
                                colors = SliderDefaults.colors(thumbColor = AccentCyan, activeTrackColor = AccentCyan),
                                modifier = Modifier.testTag("slider_ram_threshold")
                            )

                            Text("Saluran Amaran (Alert Channels):", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = chWebmail, onCheckedChange = { chWebmail = it }, modifier = Modifier.testTag("checkbox_webmail"))
                                Text("Webmail Box", color = Color.White, fontSize = 11.sp)
                                
                                Checkbox(checked = chTelegram, onCheckedChange = { chTelegram = it }, modifier = Modifier.testTag("checkbox_telegram"))
                                Text("Telegram Bot", color = Color.White, fontSize = 11.sp)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = chSms, onCheckedChange = { chSms = it }, modifier = Modifier.testTag("checkbox_sms"))
                                Text("Mesej SMS", color = Color.White, fontSize = 11.sp)
                            }

                            OutlinedTextField(
                                value = targetMail,
                                onValueChange = { targetMail = it },
                                label = { Text("Hubungi Email Pentadbir") },
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentCyan,
                                    unfocusedBorderColor = LightGridLine,
                                    focusedLabelColor = AccentCyan,
                                    unfocusedLabelColor = Color.Gray
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("input_alert_email")
                            )

                            Button(
                                onClick = {
                                    viewModel.saveMonitoringConfig(
                                        cpuThreshold = cpuLimitInput.roundToInt(),
                                        ramThreshold = ramLimitInput.roundToInt(),
                                        notificationEmail = targetMail.trim(),
                                        channelWebmail = chWebmail,
                                        channelTelegram = chTelegram,
                                        channelSms = chSms,
                                        nginxAlert = true,
                                        mysqlAlert = true
                                    )
                                    showTestFinishedBanner = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("btn_save_monitoring_config")
                            ) {
                                Text("Simpan Konfigurasi & Uji Sensor", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (showTestFinishedBanner) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF261D4C)),
                            border = BorderStroke(1.dp, Color(0xFFD0BCFF)),
                            modifier = Modifier.fillMaxWidth().testTag("simulation_success_banner")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFD0BCFF)))
                                Column {
                                    Text("KONFIGURASI BERJAYA DISIMPAN", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text("Pemberitahuan amaran dicuba ke saluran pilihan anda sekiranya CPU > ${cpuLimitInput.roundToInt()}%!", color = Color.LightGray, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                val cardList by viewModel.allSavedCards.collectAsStateWithLifecycle()
                var cOwner by remember { mutableStateOf("") }
                var cNumber by remember { mutableStateOf("") }
                var cExpiry by remember { mutableStateOf("") }
                var cCvc by remember { mutableStateOf("") }
                var cardBrandSelect by remember { mutableStateOf("Visa") }

                var manualWaySelect by remember { mutableStateOf("CIMB") }
                var manualAmtSelected by remember { mutableStateOf("50") }
                var currentSimulatedWallet by remember { mutableStateOf(150.0) }
                var invoiceCodeSimulation by remember { mutableStateOf<String?>(null) }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2C24)),
                        border = BorderStroke(1.dp, Color(0xFF10B981)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Baki Dompet Simulasian (Account Balance)", color = Color.LightGray, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("RM ${String.format(Locale.ROOT, "%.2f", currentSimulatedWallet)}", color = Color(0xFF10B981), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(Icons.Default.CreditCard, "Wallet", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }

                    Text("Tambah Kad Kredit / Debit Baru", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        border = BorderStroke(1.dp, LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (cardBrandSelect == "Visa") Color(0xFF1976D2) else Color(0xFF35343A), RoundedCornerShape(8.dp))
                                        .border(1.dp, if (cardBrandSelect == "Visa") AccentCyan else LightGridLine, RoundedCornerShape(8.dp))
                                        .clickable { cardBrandSelect = "Visa" }
                                        .padding(vertical = 8.dp)
                                        .testTag("brand_select_visa"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Visa", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (cardBrandSelect == "Mastercard") Color(0xFFE65100) else Color(0xFF35343A), RoundedCornerShape(8.dp))
                                        .border(1.dp, if (cardBrandSelect == "Mastercard") AccentCyan else LightGridLine, RoundedCornerShape(8.dp))
                                        .clickable { cardBrandSelect = "Mastercard" }
                                        .padding(vertical = 8.dp)
                                        .testTag("brand_select_mastercard"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Mastercard", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            OutlinedTextField(
                                value = cOwner,
                                onValueChange = { cOwner = it },
                                label = { Text("Nama Pemilik Kad") },
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentCyan,
                                    unfocusedBorderColor = LightGridLine,
                                    focusedLabelColor = AccentCyan,
                                    unfocusedLabelColor = Color.Gray
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("input_card_owner")
                            )

                            OutlinedTextField(
                                value = cNumber,
                                onValueChange = { cNumber = it },
                                label = { Text("Nombor Kad (16 digit)") },
                                textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AccentCyan,
                                    unfocusedBorderColor = LightGridLine,
                                    focusedLabelColor = AccentCyan,
                                    unfocusedLabelColor = Color.Gray
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("input_card_number")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = cExpiry,
                                    onValueChange = { cExpiry = it },
                                    label = { Text("MM/YY") },
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentCyan,
                                        unfocusedBorderColor = LightGridLine,
                                        focusedLabelColor = AccentCyan,
                                        unfocusedLabelColor = Color.Gray
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).height(56.dp).testTag("input_card_expiry")
                                )

                                OutlinedTextField(
                                    value = cCvc,
                                    onValueChange = { cCvc = it },
                                    label = { Text("CVC") },
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 13.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentCyan,
                                        unfocusedBorderColor = LightGridLine,
                                        focusedLabelColor = AccentCyan,
                                        unfocusedLabelColor = Color.Gray
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f).height(56.dp).testTag("input_card_cvc")
                                )
                            }

                            Button(
                                onClick = {
                                    if (cOwner.isNotBlank() && cNumber.isNotBlank() && cExpiry.isNotBlank() && cCvc.isNotBlank()) {
                                        viewModel.saveCard(
                                            cardholderName = cOwner.trim(),
                                            cardNumber = cNumber.trim(),
                                            expiryDate = cExpiry.trim(),
                                            cvc = cCvc.trim(),
                                            cardType = cardBrandSelect
                                        )
                                        cOwner = ""
                                        cNumber = ""
                                        cExpiry = ""
                                        cCvc = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("btn_save_card")
                            ) {
                                Text("Urus & Simpan Kad", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (cardList.isNotEmpty()) {
                        Text("Senarai Kad Tersimpan", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        cardList.forEach { card ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF26262B)),
                                border = BorderStroke(1.dp, LightGridLine),
                                modifier = Modifier.fillMaxWidth().testTag("card_row_${card.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .background(if (card.cardType == "Visa") Color(0xFF1976D2) else Color(0xFFE65100), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(card.cardType, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column {
                                            Text(card.cardNumber, color = Color.White, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                                            Text(card.cardholderName.uppercase() + " (${card.expiryDate})", color = Color.Gray, fontSize = 10.sp)
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.deleteSavedCard(card.id) },
                                        modifier = Modifier.testTag("btn_delete_card_${card.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, "Padam Kad", tint = Color(0xFFF2B8B5), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    Text("Pilihan Bayaran Langsung (Manual Transfer)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        border = BorderStroke(1.dp, AccentCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Sila pindah dana manual terus ke mana-mana akaun berikut:", color = Color.LightGray, fontSize = 11.sp)
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF4C1D1D), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFFE57373), RoundedCornerShape(8.dp))
                                    .padding(12.dp).testTag("card_bank_cimb"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("CIMB BANK MALAYSIA", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("7016657934", color = Color.White, fontSize = 16.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    Text("Penama: cPanel Mobile Direct Ltd", color = Color.White.copy(0.7f), fontSize = 10.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text("PILIHAN 1", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0D47A1), RoundedCornerShape(8.dp))
                                    .border(1.dp, Color(0xFF64B5F6), RoundedCornerShape(8.dp))
                                    .padding(12.dp).testTag("card_bank_tng"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("TNG DUITNOW WALLET ID", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("170997196374", color = Color.White, fontSize = 16.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    Text("Penama: Touch 'N Go Merchant Host", color = Color.White.copy(0.7f), fontSize = 10.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text("PILIHAN 2", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Text("Borang Pengesahan Tambah Nilai Manual (Deposit Simulasian)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlate),
                        border = BorderStroke(1.dp, LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Akaun Pembayaran Sasaran:", color = Color.LightGray, fontSize = 11.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (manualWaySelect == "CIMB") Color(0xFFC52B27) else Color(0xFF35343A), RoundedCornerShape(8.dp))
                                        .clickable { manualWaySelect = "CIMB" }
                                        .padding(vertical = 10.dp)
                                        .testTag("target_way_cimb"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Pindahan CIMB", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (manualWaySelect == "TNG") Color(0xFF005FAF) else Color(0xFF35343A), RoundedCornerShape(8.dp))
                                        .clickable { manualWaySelect = "TNG" }
                                        .padding(vertical = 10.dp)
                                        .testTag("target_way_tng"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("TNG DuitNow", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Text("Pilih Amaun Tambah Nilai (Amount):", color = Color.LightGray, fontSize = 11.sp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val ams = listOf("10", "50", "150", "300")
                                ams.forEach { a ->
                                    val isSelected = manualAmtSelected == a
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) AccentCyan else Color(0xFF35343A))
                                            .clickable { manualAmtSelected = a }
                                            .padding(vertical = 8.dp)
                                            .testTag("amt_chip_$a"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("RM $a", color = if (isSelected) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    val addValue = manualAmtSelected.toDoubleOrNull() ?: 0.0
                                    currentSimulatedWallet += addValue
                                    invoiceCodeSimulation = "TXN-${System.currentTimeMillis().toString().takeLast(7)}"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TerminalGreen),
                                modifier = Modifier.fillMaxWidth().height(42.dp).testTag("btn_confirm_deposit")
                            ) {
                                Text("Sahkan Bayaran Manual & Kredit Dana", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (invoiceCodeSimulation != null) {
                    Dialog(onDismissRequest = { invoiceCodeSimulation = null }) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFF10B981))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Default.Check, null, tint = TerminalGreen, modifier = Modifier.size(48.dp))
                                
                                Text("PINDAHAN BERJAYA!", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                
                                HorizontalDivider(color = LightGridLine)
                                
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Saluran Penerima:", color = Color.LightGray, fontSize = 11.sp)
                                    Text(if (manualWaySelect == "CIMB") "CIMB (7016657934)" else "TNG (170997196374)", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("No Resit Transaksi:", color = Color.LightGray, fontSize = 11.sp)
                                    Text(invoiceCodeSimulation!!, color = AccentCyan, fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Amaun Dikreditkan:", color = Color.LightGray, fontSize = 11.sp)
                                    Text("RM $manualAmtSelected.00", color = TerminalGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Baki Dompet Baru:", color = Color.LightGray, fontSize = 11.sp)
                                    Text("RM ${String.format(Locale.ROOT, "%.2f", currentSimulatedWallet)}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Text("Pindahan berjaya disahkan dan dikreditkan ke baki simulasian anda. Terima kasih!", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))

                                Button(
                                    onClick = { invoiceCodeSimulation = null },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                                    modifier = Modifier.fillMaxWidth().height(36.dp).testTag("btn_close_receipt")
                                ) {
                                    Text("Selesai", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 2. FILE MANAGER SCREEN (INTERACTIVE WITH EDITING/PERMS)
// ----------------------------------------------------
@Composable
fun FileManagerScreen(
    allFiles: List<CPanelFile>,
    viewModel: CPanelViewModel
) {
    val currentPath by viewModel.currentFilePath.collectAsStateWithLifecycle()
    val editingFile by viewModel.editingFile.collectAsStateWithLifecycle()
    val permsFile by viewModel.permissionsTargetFile.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var createIsFolder by remember { mutableStateOf(false) }
    var createNameInput by remember { mutableStateOf("") }

    // Filter files present in the current subdirectory
    val visibleFiles = allFiles.filter { it.path == currentPath }

    if (editingFile != null) {
        // CODE EDITOR SUB-SCREEN
        var draftContent by remember(editingFile) { mutableStateOf(editingFile?.content ?: "") }
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.editingFile.value = null }) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                }
                Text(
                    text = "Editor: ${editingFile?.name}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Button(
                    onClick = { viewModel.saveFileContent(editingFile!!, draftContent) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Simpan", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .background(Color.Black, RoundedCornerShape(8.dp))
                    .border(1.dp, LightGridLine, RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                TextField(
                    value = draftContent,
                    onValueChange = { draftContent = it },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = TerminalGreen
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    } else if (permsFile != null) {
        // PERMISSIONS CHMOD EDIT PANEL
        var chmodStr by remember(permsFile) { mutableStateOf(permsFile?.permissions ?: "0644") }
        
        Dialog(onDismissRequest = { viewModel.permissionsTargetFile.value = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlate),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Sunting Kebenaran (CHMOD)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Fail: ${permsFile?.name}", color = Color.LightGray, fontSize = 12.sp)

                    OutlinedTextField(
                        value = chmodStr,
                        onValueChange = { if (it.length <= 4) chmodStr = it },
                        label = { Text("CHMOD kod") },
                        placeholder = { Text("Contoh: 0755") },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontFamily = FontFamily.Monospace),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentCyan,
                            unfocusedBorderColor = LightGridLine
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { chmodStr = "0755" },
                            colors = ButtonDefaults.buttonColors(containerColor = LightGridLine),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("0755 Folder", fontSize = 10.sp, color = Color.White)
                        }
                        
                        Button(
                            onClick = { chmodStr = "0644" },
                            colors = ButtonDefaults.buttonColors(containerColor = LightGridLine),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("0644 File", fontSize = 10.sp, color = Color.White)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { viewModel.permissionsTargetFile.value = null }) {
                            Text("Batal", color = Color.White)
                        }
                        Button(
                            onClick = { viewModel.updatePermissions(permsFile!!, chmodStr) },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan)
                        ) {
                            Text("Tukar", color = Color.Black)
                        }
                    }
                }
            }
        }
    } else {
        // MAIN EXPLORER SUB-SCREEN
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Pengurus Fail (File Manager)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Urus fail awam website", fontSize = 12.sp, color = AccentCyan)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = {
                            createIsFolder = true
                            createNameInput = ""
                            showCreateDialog = true
                        }
                    ) {
                        Icon(Icons.Default.CreateNewFolder, "New Folder", tint = AccentCyan)
                    }
                    IconButton(
                        onClick = {
                            createIsFolder = false
                            createNameInput = ""
                            showCreateDialog = true
                        }
                    ) {
                        Icon(Icons.Default.NoteAdd, "New File", tint = AccentCyan)
                    }
                }
            }

            // Path Breadcrumbs & Traversal Back button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSlate, RoundedCornerShape(8.dp))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Folder, "Path", tint = Color.White.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = if (currentPath.isEmpty()) "/" else "/$currentPath",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (currentPath.isNotEmpty()) {
                    TextButton(onClick = { viewModel.goBackParentFolder() }) {
                        Text("<- Ke Atas", color = AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Files Grid/List Catalog
            if (visibleFiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(CardSlate.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.FolderOpen, "Kosong", tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Folder ini kosong.", color = Color.LightGray, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(CardSlate.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visibleFiles) { file ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CardSlate, RoundedCornerShape(8.dp))
                                .clickable {
                                    if (file.isFolder) {
                                        val nextPath = if (currentPath.isEmpty()) file.name else "$currentPath/${file.name}"
                                        viewModel.openFolder(nextPath)
                                    } else {
                                        viewModel.editingFile.value = file
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (file.isFolder) Icons.Default.Folder else Icons.Default.Description,
                                contentDescription = "Item",
                                tint = if (file.isFolder) Color(0xFFFBBF24) else Color(0xFF93C5FD),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Text("Perms: ${file.permissions}", color = AccentCyan, fontSize = 11.sp)
                                    if (!file.isFolder) {
                                        Text("${file.sizeKb} KB", color = Color.LightGray, fontSize = 11.sp)
                                    }
                                }
                            }

                            // Chmod trigger & delete actions
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .background(LightGridLine, RoundedCornerShape(4.dp))
                                        .clickable { viewModel.permissionsTargetFile.value = file }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text("chmod", color = Color.White, fontSize = 10.sp)
                                }

                                IconButton(
                                    onClick = { viewModel.deleteFile(file) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Create file / folder
    if (showCreateDialog) {
        Dialog(onDismissRequest = { showCreateDialog = false }) {
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (createIsFolder) "Tambah Folder Baru" else "Tambah Fail Baru",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = createNameInput,
                        onValueChange = { createNameInput = it },
                        label = { Text("Nama item") },
                        placeholder = { Text(if (createIsFolder) "public_html" else "index.php") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = AccentCyan,
                            unfocusedBorderColor = LightGridLine
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showCreateDialog = false }) {
                            Text("Batal", color = Color.LightGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (createNameInput.isNotEmpty()) {
                                    viewModel.createNewFileOrFolder(createNameInput, createIsFolder)
                                    showCreateDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan)
                        ) {
                            Text("Tambah", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 3. WEBSITE BUILDER SCREEN (TEMPLATE & INTERACTIVE DESIGNER)
// ----------------------------------------------------
@Composable
fun WebsiteBuilderScreen(
    allDomains: List<CPanelDomain>,
    allWebSites: List<CPanelWebSite>,
    viewModel: CPanelViewModel
) {
    val activeSite by viewModel.activeBuilderSite.collectAsStateWithLifecycle()

    if (activeSite != null) {
        // BUILDER WYSIWYG INTERFACE
        var title by remember { mutableStateOf(activeSite!!.title) }
        var template by remember { mutableStateOf(activeSite!!.template) }
        var heroText by remember { mutableStateOf(activeSite!!.heroText) }
        var bodyText by remember { mutableStateOf(activeSite!!.bodyText) }
        var colorHex by remember { mutableStateOf(activeSite!!.accentColor) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.activeBuilderSite.value = null }) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                }
                Text("Website Editor: ${activeSite!!.domain}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                Button(
                    onClick = {
                        viewModel.updateBuilderSite(
                            activeSite!!.copy(
                                title = title,
                                template = template,
                                heroText = heroText,
                                bodyText = bodyText,
                                accentColor = colorHex,
                                isPublished = true
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan)
                ) {
                    Text("Publish", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            // Input Params
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Butiran Struktur Laman Web", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tajuk Laman (Tab Title)", color = Color.White) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Template choice chips
                    Text("Pilih Template Modular:", color = Color.White, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Blog", "E-Commerce", "Portfolio").forEach { t ->
                            val active = template == t
                            Box(
                                modifier = Modifier
                                    .background(if (active) AccentCyan else LightGridLine, RoundedCornerShape(8.dp))
                                    .clickable { template = t }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(t, color = if (active) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = heroText,
                        onValueChange = { heroText = it },
                        label = { Text("Tajuk Utama (Hero Heading)", color = Color.White) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bodyText,
                        onValueChange = { bodyText = it },
                        label = { Text("Kandungan Perenggan (Body Paragraph)", color = Color.White) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    // Accent Colors
                    Text("Warna Aksentuasi Utama (Accent Theme):", color = Color.White, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val accentColors = listOf("#06B6D4", "#FF1493", "#10B981", "#F59E0B", "#6366F1")
                        accentColors.forEach { hex ->
                            val colorValue = Color(android.graphics.Color.parseColor(hex))
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(colorValue)
                                    .border(
                                        width = if (colorHex == hex) 3.dp else 0.dp,
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { colorHex = hex }
                            )
                        }
                    }
                }
            }

            // LIVE WYSIWYG INTEGRATED MOBILE PREVIEW CARD
            Text("Preview Interaktif Laman Web Mudah Alih", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            
            val themeColor = Color(android.graphics.Color.parseColor(colorHex))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(180.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(themeColor)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    // Mobile Hero Graphic
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(Color(0xFFF1F5F9))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(heroText, color = themeColor, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(bodyText, color = Color.DarkGray, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }

                    // Footer
                    Box(modifier = Modifier.fillMaxWidth().background(Color.White).padding(4.dp), contentAlignment = Alignment.Center) {
                        Text("Dicipta melalui cPanel Website Builder", color = Color.LightGray, fontSize = 7.sp)
                    }
                }
            }
        }
    } else {
        // MAIN CATALOG BUILDER SCREEN WITH CUSTOM TAB SEGMENTS
        var activeBuilderSubTab by remember { mutableStateOf(0) } // 0 = Laman Web Aktif, 1 = Pakej & Katalog Template

        // Data classes and template definitions
        val catalogTemplates = remember {
            listOf(
                Triple(
                    "Kopi & Roti Kampung",
                    "Plan 1 (Asas/Pemula) • RM 200",
                    "#F59E0B"
                ) to listOf(
                    "Portfolio",
                    "Aroma Kopi Kampung Asli",
                    "Nikmati kopi tradisional dan roti bakar segar buatan tangan setiap pagi di warung kami.",
                    "Sangat berbaloi untuk kafe, gerai makan, & tapak promosi digital murah!",
                    "Satu Halaman Landas Laju", "Integrasi Hubungi WhatsApp", "Hosting Percuma 3 Bulan"
                ),
                Triple(
                    "Butik Hijab Indah Store",
                    "Plan 1 (Asas/Pemula) • RM 200",
                    "#FF1493"
                ) to listOf(
                    "Portfolio",
                    "Koleksi Hijab Moden & Sopan",
                    "Gandingan fabrik berkualiti premium sedia digayakan untuk sebarang majlis dan aktiviti harian anda.",
                    "Khas untuk peniaga dropship pakaian & butik menubuhkan kedai catalog WhatsApp.",
                    "Katalog Gambar Kompak", "Butang Direct Order PM", "SSL Sijil Percuma"
                ),
                Triple(
                    "Global Inovasi Corp",
                    "Plan 2 (Perniagaan/SME) • RM 720",
                    "#10B981"
                ) to listOf(
                    "Blog",
                    "Solusi Digital & Awanan Syarikat",
                    "Kami memacu digitalisasi industri SME dengan sistem sokongan automatik dan keselamatan bertaraf perusahaan.",
                    "Reka bentuk korporat, berpatutan dengan liputan penjenamaan perniagaan lengkap.",
                    "5 Halaman Utama Profesional", "SEO Suite Optimasi Google", "Borang Pertanyaan Berfungsi"
                ),
                Triple(
                    "Jom Makan Restoran Hub",
                    "Plan 2 (Perniagaan/SME) • RM 720",
                    "#E65100"
                ) to listOf(
                    "Blog",
                    "Nasi Lemak Ayam Berempah Padu",
                    "Resipi turun temurun sejak 1982, kini sedia dinikmati dengan tempahan atas talian pantas.",
                    "Sangat berpatutan untuk publisiti kafe, restoran, katering, atau menu sebaran digital.",
                    "Menu Visual Navigasi Mudah", "Peta Lokasi Google Terbina", "Sistem Tempahan Meja"
                ),
                Triple(
                    "Pasar Segar Marketplace",
                    "Plan 3 (E-Dagang Enterprise) • RM 2370",
                    "#06B6D4"
                ) to listOf(
                    "E-Commerce",
                    "Barang Dapur Segar Terus ke Rumah",
                    "Koleksi sayur organik, daging segar ladang, dan barangan runcit dengan jaminan kualiti.",
                    "Gedung e-dagang penuh jualan matang, pelaburan terbaik untuk jualan automatik tanpa henti!",
                    "Sistem Troli & Bakul Belanja", "Gerbang Pembayaran FPX Terus", "Pengurusan Stok & Inventori"
                ),
                Triple(
                    "TechBook Booking System",
                    "Plan 3 (E-Dagang Enterprise) • RM 2370",
                    "#6366F1"
                ) to listOf(
                    "E-Commerce",
                    "Sistem Tempahan Slot Mudah",
                    "Urus temujanji klinik, salon, atau sewaan ruang pejabat anda secara automatik.",
                    "Sistem penjadualan tersusun untuk klinik swasta, ejen insurans, atau spa kecantikan.",
                    "Kalendar Slot Masa Nyata", "Pembayaran Deposit Automatik", "Alert Emel & SMS Notifikasi"
                )
            )
        }

        var selectedTemplateToInstall by remember { mutableStateOf<Pair<Triple<String, String, String>, List<String>>?>(null) }
        var targetWebSiteToOverWrite by remember { mutableStateOf<CPanelWebSite?>(null) }
        var activePaymentItem by remember { mutableStateOf<Triple<String, String, Double>?>(null) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Website Builder", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Bina laman web responsif pantas bersedia tanpa pengaturcaraan rumit", fontSize = 11.sp, color = AccentCyan)

            // SUB TAB HEADERS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF222126), RoundedCornerShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Laman Web Aktif", "Pakej & Katalog Reka Bentuk").forEachIndexed { index, title ->
                    val isSelected = activeBuilderSubTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = if (isSelected) AccentCyan else Color.Transparent,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { activeBuilderSubTab = index }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) Color.Black else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (activeBuilderSubTab == 0) {
                // TAB 0: ACTIVE WEBSITES LIST
                if (allWebSites.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                        Text("Sila setup atau sambung domain terlebih dahulu di tab cPanel.", color = Color.White)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(allWebSites) { site ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSlate),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(site.domain, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Text("Template Kategori: ${site.template}", color = Color.LightGray, fontSize = 11.sp)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = if (site.isPublished) Color(0xFF065F46) else Color(0xFF991B1B),
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = if (site.isPublished) "Published" else "Draft",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Hero Heading: ${site.heroText}", maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val accCol = Color(android.graphics.Color.parseColor(site.accentColor))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(accCol))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Warna Tema", color = Color.LightGray, fontSize = 11.sp)
                                        }

                                        Button(
                                            onClick = { viewModel.selectSiteForBuilder(site) },
                                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("Edit Web", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // TAB 1: PRICING PLANS & DESIGN CATALOG (3 PLANS: RM200, RM720, RM2370)
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // SECTION 1: 3 PRICING PLANS
                    item {
                        Text(
                            text = "Pilih Pelan Pembangunan Laman Web",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Dapatkan harga berbaloi & berpatutan mengikut keperluan saiz projek anda.",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }

                    // Horizontal/Scrollable List of 3 Plans
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // PLAN 1: RM200
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                                modifier = Modifier.width(180.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF78350F), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Asas Starter", color = Color(0xFFFBBF24), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("RM 200", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    Text("Sekali Bayar", color = Color.Gray, fontSize = 9.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Sangat berbaloi untuk idea baru & landing page ringkas.", color = Color.LightGray, fontSize = 10.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    listOf("1 Halaman Landas", "Sambungan Domain", "Butang Hubungi WA").forEach { feat ->
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                            Icon(Icons.Default.Check, "Checked", tint = Color(0xFFF59E0B), modifier = Modifier.size(10.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(feat, color = Color.White, fontSize = 9.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { activePaymentItem = Triple("Asas Starter", "Pelan Pembangunan Web", 200.0) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().height(32.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("Tempah & Bayar", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // PLAN 2: RM720
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                border = BorderStroke(2.dp, AccentCyan),
                                modifier = Modifier.width(190.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF3B0764), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("SME Biz Pro", color = AccentCyan, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFFF1493), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("TERLARIS", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("RM 720", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    Text("Berpatutan / Siap", color = Color.Gray, fontSize = 9.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Terbaik untuk kedai servis syarikat atau pelan profil SME.", color = Color.LightGray, fontSize = 10.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    listOf("Sehingga 5 Halaman", "Google Maps Terbina", "SEO Suite Lengkap", "Borang Pertanyaan").forEach { feat ->
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                            Icon(Icons.Default.Check, "Checked", tint = AccentCyan, modifier = Modifier.size(10.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(feat, color = Color.White, fontSize = 9.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { activePaymentItem = Triple("SME Biz Pro", "Pelan Pembangunan Web", 720.0) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().height(32.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("Tempah & Bayar", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            // PLAN 3: RM2370
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                border = BorderStroke(1.dp, Color(0xFF10B981)),
                                modifier = Modifier.width(180.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF064E3B), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("E-Shop Enterprise", color = Color(0xFF34D399), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("RM 2370", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                                    Text("Pakej Lengkap", color = Color.Gray, fontSize = 9.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Sistem E-Dagang premium dengan fungsi pembayaran jualan automatik.", color = Color.LightGray, fontSize = 10.sp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    listOf("Laman Tanpa Had", "Troli & FPX Bayar", "Dashboard Sales", "Bantuan VIP 24/7").forEach { feat ->
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                            Icon(Icons.Default.Check, "Checked", tint = Color(0xFF10B981), modifier = Modifier.size(10.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(feat, color = Color.White, fontSize = 9.sp)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Button(
                                        onClick = { activePaymentItem = Triple("E-Shop Enterprise", "Pelan Pembangunan Web", 2370.0) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().height(32.dp),
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("Tempah & Bayar", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // SECTION 2: WEB DESIGN CATALOG
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Katalog Tempahan Reka Bentuk Web",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Pilih susun atur menakjubkan ini untuk jualan web pantas anda.",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }

                    // Rendering the Catalog Templates cards
                    items(catalogTemplates) { itemPair ->
                        val tripleInfo = itemPair.first
                        val details = itemPair.second

                        val name = tripleInfo.first
                        val planInfo = tripleInfo.second
                        val hexCol = tripleInfo.third

                        val category = details[0]
                        val hero = details[1]
                        val body = details[2]
                        val feedback = details[3]
                        val featuresList = details.subList(4, details.size)

                        val themeColor = Color(android.graphics.Color.parseColor(hexCol))

                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlate),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                // Title and Badges
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = name,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = planInfo,
                                                color = themeColor,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    // Category badge
                                    Box(
                                        modifier = Modifier
                                            .background(themeColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .border(1.dp, themeColor, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = category,
                                            color = themeColor,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = feedback,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // UI Preview Screen Mockup (A miniature of the dynamic website)
                                Text("Lakaran Rupa Web (Mockup Digital Preview):", color = Color.Gray, fontSize = 9.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        // Header bar
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(themeColor)
                                                .padding(4.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        }
                                        // Body visual
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .background(Color(0xFFF8FAFC))
                                                .padding(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(hero, color = themeColor, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(body, color = Color.Gray, fontSize = 8.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Features highlights list
                                Text("Butiran Struktur Berbaloi:", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Column(modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    featuresList.forEach { feat ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Check, "Done", tint = themeColor, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(feat, color = Color.LightGray, fontSize = 10.sp)
                                        }
                                    }
                                }

                                HorizontalDivider(color = LightGridLine, modifier = Modifier.padding(vertical = 4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val price = if (planInfo.contains("200")) 200.0 else if (planInfo.contains("720")) 720.0 else 2370.0
                                            activePaymentItem = Triple(name, planInfo, price)
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = themeColor),
                                        border = BorderStroke(1.dp, themeColor),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.ShoppingCart, "Order", tint = themeColor, modifier = Modifier.size(12.dp))
                                            Text("Tempah & Bayar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = themeColor)
                                        }
                                    }

                                    Button(
                                        onClick = { selectedTemplateToInstall = itemPair },
                                        colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Default.Create, "Pasang", tint = Color.White, modifier = Modifier.size(12.dp))
                                            Text("Pasang Reka Bentuk", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // DESIGN SELECTION POPUP DIALOG
        if (selectedTemplateToInstall != null) {
            val templateName = selectedTemplateToInstall!!.first.first
            val templateTier = selectedTemplateToInstall!!.first.second
            val templateHex = selectedTemplateToInstall!!.first.third
            val templateCategory = selectedTemplateToInstall!!.second[0]
            val templateHero = selectedTemplateToInstall!!.second[1]
            val templateBody = selectedTemplateToInstall!!.second[2]

            val tColor = Color(android.graphics.Color.parseColor(templateHex))

            Dialog(onDismissRequest = { selectedTemplateToInstall = null }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    border = BorderStroke(1.dp, LightGridLine),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .wrapContentHeight()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Laksana Pemasangan Web",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            IconButton(
                                onClick = { selectedTemplateToInstall = null },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = Color.Gray
                                )
                            }
                        }

                        Text(
                            text = "Anda bersedia untuk memasang rupa laman rekabentuk template berikut ke pelayan web tempatan anda:",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(tColor)
                            )
                            Column {
                                Text(templateName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("$templateCategory • $templateTier", color = Color.LightGray, fontSize = 10.sp)
                            }
                        }

                        HorizontalDivider(color = LightGridLine)

                        Text(
                            text = "Pilih Laman Domain Sasaran:",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )

                        if (allWebSites.isEmpty()) {
                            Text(
                                text = "Tiada domain aktif ditemui. Sila bina atau setup sambungan nama domain terlebih dahulu di tab cPanel.",
                                color = Color.Red,
                                fontSize = 11.sp
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 140.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                allWebSites.forEach { site ->
                                    val isSelected = targetWebSiteToOverWrite?.id == site.id
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = if (isSelected) Color(0xFF1E1B4B) else Color(0xFF222126),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) AccentCyan else LightGridLine,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { targetWebSiteToOverWrite = site }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(site.domain, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("Sedia ada: ${site.title} (${site.template})", color = Color.Gray, fontSize = 9.sp)
                                        }
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { targetWebSiteToOverWrite = site },
                                            colors = RadioButtonDefaults.colors(selectedColor = AccentCyan)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = LightGridLine)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { selectedTemplateToInstall = null },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                border = BorderStroke(1.dp, LightGridLine)
                            ) {
                                Text("Batal", fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    if (targetWebSiteToOverWrite != null) {
                                        val site = targetWebSiteToOverWrite!!
                                        viewModel.updateBuilderSite(
                                            site.copy(
                                                title = templateName,
                                                template = templateCategory,
                                                heroText = templateHero,
                                                bodyText = templateBody,
                                                accentColor = templateHex,
                                                isPublished = true
                                            )
                                        )
                                        selectedTemplateToInstall = null
                                        targetWebSiteToOverWrite = null
                                    }
                                },
                                enabled = targetWebSiteToOverWrite != null,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentCyan,
                                    disabledContainerColor = Color.Gray
                                )
                            ) {
                                Text("Sahkan Pemasangan", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        if (activePaymentItem != null) {
            val (itemName, itemTier, itemCost) = activePaymentItem!!
            var selectedChannel by remember { mutableStateOf("Maybank") }
            var accountIdInput by remember { mutableStateOf("") }
            var phoneInput by remember { mutableStateOf("") }
            var paymentStage by remember { mutableStateOf(0) } // 0 = checkout details, 1 = loading, 2 = success receipt
            var loadingStatusText by remember { mutableStateOf("Menghubungkan ke gerbang pembayaran selamat...") }
            val context = LocalContext.current

            LaunchedEffect(paymentStage) {
                if (paymentStage == 1) {
                    kotlinx.coroutines.delay(800)
                    loadingStatusText = "Mengesahkan maklumat akaun $selectedChannel..."
                    kotlinx.coroutines.delay(800)
                    loadingStatusText = "Memproses pindahan RM ${String.format(Locale.ROOT, "%.2f", itemCost)}..."
                    kotlinx.coroutines.delay(800)
                    loadingStatusText = "Transaksi diluluskan! Menjana bil digital..."
                    kotlinx.coroutines.delay(600)
                    paymentStage = 2
                }
            }

            Dialog(onDismissRequest = { activePaymentItem = null }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlate),
                    border = BorderStroke(1.dp, LightGridLine),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .wrapContentHeight(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Title Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Payment, "Payment", tint = AccentCyan, modifier = Modifier.size(20.dp))
                                Text(
                                    text = if (paymentStage == 2) "Resit Pembayaran Digital" else "Gerbang Pembayaran Selamat FPX",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            IconButton(onClick = { activePaymentItem = null }) {
                                Icon(Icons.Default.Close, "Close", tint = Color.Gray, modifier = Modifier.size(20.dp))
                            }
                        }

                        HorizontalDivider(color = LightGridLine)

                        if (paymentStage == 0) {
                            // STAGE 0: Enter Details & Select Payment Channel
                            Text("Butiran Tempahan Laman Web:", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(itemName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(itemTier, color = AccentCyan, fontSize = 10.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Jumlah Perlu Bayar: RM ${String.format(Locale.ROOT, "%.2f", itemCost)}",
                                        color = TerminalGreen,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }

                            // Payment channels selection
                            Text("Pilih Saluran Pembayaran Online:", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                            // Maybank, CIMB
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Maybank", "CIMB").forEach { channelName ->
                                    val isSel = selectedChannel == channelName
                                    val brandColor = if (channelName == "Maybank") Color(0xFFFFB300) else Color(0xFF991B1B)
                                    val highlightColor = if (channelName == "Maybank") Color.Black else Color.White
                                    
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSel) brandColor else Color(0xFF222126),
                                            contentColor = if (isSel) highlightColor else Color.LightGray
                                        ),
                                        border = BorderStroke(1.dp, if (isSel) Color.White else LightGridLine),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clickable { selectedChannel = channelName }
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (channelName == "Maybank") "Maybank2U" else "CIMB Clicks",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // RHB, Public Bank
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("RHB", "Public Bank").forEach { channelName ->
                                    val isSel = selectedChannel == channelName
                                    val brandColor = if (channelName == "RHB") Color(0xFF1E3A8A) else Color(0xFFDC2626)
                                    val highlightColor = Color.White
                                    
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSel) brandColor else Color(0xFF222126),
                                            contentColor = if (isSel) highlightColor else Color.LightGray
                                        ),
                                        border = BorderStroke(1.dp, if (isSel) Color.White else LightGridLine),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clickable { selectedChannel = channelName }
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = channelName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // E-Wallets: Touch 'n Go, Shopee Pay
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Touch 'n Go", "Shopee Pay").forEach { channelName ->
                                    val isSel = selectedChannel == channelName
                                    val brandColor = if (channelName == "Touch 'n Go") Color(0xFF1E40AF) else Color(0xFFEA580C)
                                    val highlightColor = Color.White
                                    
                                    Card(
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSel) brandColor else Color(0xFF222126),
                                            contentColor = if (isSel) highlightColor else Color.LightGray
                                        ),
                                        border = BorderStroke(1.dp, if (isSel) Color.White else LightGridLine),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clickable { selectedChannel = channelName }
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = channelName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // Google Pay
                            val isGooglePaySel = selectedChannel == "Google Pay"
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isGooglePaySel) Color(0xFF475569) else Color(0xFF222126),
                                    contentColor = if (isGooglePaySel) Color.White else Color.LightGray
                                ),
                                border = BorderStroke(1.dp, if (isGooglePaySel) Color.White else LightGridLine),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .clickable { selectedChannel = "Google Pay" }
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Google Pay",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Input details based on selected channel
                            if (selectedChannel in listOf("Maybank", "CIMB", "RHB", "Public Bank")) {
                                OutlinedTextField(
                                    value = accountIdInput,
                                    onValueChange = { accountIdInput = it },
                                    label = { Text("ID Pengguna FPX perbankan", color = Color.Gray) },
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentCyan,
                                        unfocusedBorderColor = LightGridLine,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                )
                            } else if (selectedChannel in listOf("Touch 'n Go", "Shopee Pay")) {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { phoneInput = it },
                                    label = { Text("Nombor Telefon Bimbit (eWallet ID)", color = Color.Gray) },
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentCyan,
                                        unfocusedBorderColor = LightGridLine,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                )
                            } else {
                                OutlinedTextField(
                                    value = accountIdInput,
                                    onValueChange = { accountIdInput = it },
                                    label = { Text("Alamat Emel Google Pay", color = Color.Gray) },
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentCyan,
                                        unfocusedBorderColor = LightGridLine,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Confirm & proceed
                            Button(
                                onClick = { paymentStage = 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = TerminalGreen),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().height(42.dp),
                                enabled = (selectedChannel in listOf("Maybank", "CIMB", "RHB", "Public Bank") && accountIdInput.isNotBlank()) ||
                                          (selectedChannel in listOf("Touch 'n Go", "Shopee Pay") && phoneInput.isNotBlank()) ||
                                          (selectedChannel == "Google Pay" && accountIdInput.isNotBlank())
                            ) {
                                Text("Sahkan & Bayar RM ${String.format(Locale.ROOT, "%.2f", itemCost)}", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                        } else if (paymentStage == 1) {
                            // STAGE 1: LOADING SPINNER
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = AccentCyan,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = loadingStatusText,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        } else {
                            // STAGE 2: DIGITAL RECEIPT WITH IN-APP TRIGGERS
                            val receiptNo = remember { "FPX-${System.currentTimeMillis().toString().takeLast(8)}" }
                            val dateString = remember {
                                SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Success",
                                        tint = TerminalGreen,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("PEMBAYARAN DILULUSKAN!", color = TerminalGreen, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Projek anda kini sedia diproses segera", color = Color.Gray, fontSize = 10.sp)
                                }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Untuk Item:", color = Color.Gray, fontSize = 10.sp)
                                            Text(itemName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Kaedah Bayaran:", color = Color.Gray, fontSize = 10.sp)
                                            Text(selectedChannel, color = Color.White, fontSize = 10.sp)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("No Rujukan FPX:", color = Color.Gray, fontSize = 10.sp)
                                            Text(receiptNo, color = AccentCyan, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Tarikh & Waktu:", color = Color.Gray, fontSize = 10.sp)
                                            Text(dateString, color = Color.White, fontSize = 10.sp)
                                        }
                                        HorizontalDivider(color = LightGridLine, modifier = Modifier.padding(vertical = 4.dp))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Jumlah Bayaran:", color = Color.Gray, fontSize = 10.sp)
                                            Text("RM ${String.format(Locale.ROOT, "%.2f", itemCost)}", color = TerminalGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }
                                }

                                Text(
                                    text = "Sila klik butang di bawah untuk menghantar resit pembayaran terus kepada wakil kami di WhatsApp atau Emel:",
                                    color = Color.LightGray,
                                    fontSize = 10.sp
                                )

                                HorizontalDivider(color = LightGridLine)

                                // ACTION BUTTONS
                                Button(
                                    onClick = {
                                        try {
                                            val textMsg = "Salam admin%2C saya telah membuat pembayaran sebanyak RM${String.format(Locale.ROOT, "%.2f", itemCost)} untuk pelan *${itemName}* melalui *${selectedChannel}* (Ref: ${receiptNo}). Sila sahkan tempahan saya segera!"
                                            val waUrl = "https://wa.me/60116872810?text=$textMsg"
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Membuka WhatsApp ke +60116872810...", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().height(40.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Phone, "WhatsApp", tint = Color.White, modifier = Modifier.size(16.dp))
                                        Text("Hantar Resit ke WhatsApp (+60116872810)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }

                                Button(
                                    onClick = {
                                        try {
                                            val subject = Uri.encode("Sahkan Tempahan Web: $itemName")
                                            val body = Uri.encode("Salam Admin,\n\nSaya telah membuat pembayaran sebanyak RM${String.format(Locale.ROOT, "%.2f", itemCost)} untuk pelan $itemName melalui $selectedChannel (Rujukan: $receiptNo).\n\nSila bantu pasangkan sistem saya segera.\n\nTerima kasih!")
                                            val mailto = "mailto:nikrazif@nasadef.com.my?subject=$subject&body=$body"
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(mailto))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Meneruskan emel ke nikrazif@nasadef.com.my...", Toast.LENGTH_LONG).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA4335)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().height(40.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Default.Email, "Email", tint = Color.White, modifier = Modifier.size(16.dp))
                                        Text("Hantar Resit ke nikrazif@nasadef.com.my", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 4. DATABASE SCREEN (MYSQL / PG COMPATIBILITY & MAPPING)
// ----------------------------------------------------
@Composable
fun DatabaseScreen(
    allDatabases: List<CPanelSqlDatabase>,
    allDbUsers: List<CPanelDbUser>,
    viewModel: CPanelViewModel
) {
    var dbNameInput by remember { mutableStateOf("") }
    var dbTypeInput by remember { mutableStateOf("MySQL") }
    var selectedUserMappingDbId by remember { mutableStateOf<Int?>(null) }
    var selectedMappedUser by remember { mutableStateOf("") }

    var dbUsernameInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Pangkalan Data (Databases)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Sokongan penuh MySQL & PostgreSQL", fontSize = 12.sp, color = AccentCyan)
        }

        // Segment 1: Cipta Database Baru
        Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Bina Pangkalan Data Baru", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                
                OutlinedTextField(
                    value = dbNameInput,
                    onValueChange = { dbNameInput = it },
                    label = { Text("Nama Database") },
                    placeholder = { Text("utama_db") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                    modifier = Modifier.fillMaxWidth()
                )

                // MySQL or PG Select toggle
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Jenis Pelayan:", color = Color.White, fontSize = 12.sp)
                    listOf("MySQL", "PostgreSQL").forEach { t ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { dbTypeInput = t }
                        ) {
                            RadioButton(
                                selected = dbTypeInput == t,
                                onClick = { dbTypeInput = t },
                                colors = RadioButtonDefaults.colors(selectedColor = AccentCyan)
                            )
                            Text(t, color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                Button(
                    onClick = {
                        if (dbNameInput.isNotEmpty()) {
                            viewModel.createDatabase(dbNameInput, dbTypeInput)
                            dbNameInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cipta Database", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Segment 2: Cipta Db User Baru
        Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Cipta Pengguna Database", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                
                OutlinedTextField(
                    value = dbUsernameInput,
                    onValueChange = { dbUsernameInput = it },
                    label = { Text("Nama Pengguna (Username)") },
                    placeholder = { Text("wp_user") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (dbUsernameInput.isNotEmpty()) {
                            viewModel.createDbUser(dbUsernameInput)
                            dbUsernameInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cipta Pengguna", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        // List Existing Databases & users mapping
        Text("Daftar Pangkalan Data Aktif", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        
        allDatabases.forEach { db ->
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .background(if (db.type == "MySQL") Color(0xFF3B82F6) else Color(0xFF10B981), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(db.type, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(db.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            
                            val userStr = db.assignedUser ?: "Tiada Pengguna Dirujuk"
                            Text("Pengguna rujukan: $userStr", color = if (db.assignedUser == null) Color.Red else Color.LightGray, fontSize = 11.sp)
                        }

                        IconButton(onClick = { viewModel.deleteDatabase(db) }) {
                            Icon(Icons.Default.Delete, "Delete", tint = Color.Red)
                        }
                    }

                    // Map action mapping User dropdown trigger
                    if (db.assignedUser == null && allDbUsers.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Link user:", color = Color.White, fontSize = 12.sp)
                            
                            // Mock assign
                            Box(
                                modifier = Modifier
                                    .background(LightGridLine, RoundedCornerShape(6.dp))
                                    .clickable {
                                        viewModel.assignUserToDatabase(db, allDbUsers.first().username)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text("Assign: ${allDbUsers.first().username}", color = AccentCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 5. EMAIL MANAGEMENT SCREEN (ACCOUNTS, FORWARD & WEBMAIL CLIENT)
// ----------------------------------------------------
@Composable
fun EmailManagerScreen(
    allEmails: List<CPanelEmail>,
    allMailMessages: List<CPanelMailMessage>,
    allDomains: List<CPanelDomain>,
    viewModel: CPanelViewModel
) {
    val activeEmailWebmail by viewModel.activeWebmailEmail.collectAsStateWithLifecycle()
    val activeReadMessage by viewModel.activeReadMessage.collectAsStateWithLifecycle()

    var showMailCreatorDialog by remember { mutableStateOf(false) }
    var mailNameInput by remember { mutableStateOf("") }
    var selectedDomainInput by remember { mutableStateOf("") }

    if (activeEmailWebmail != null) {
        // FULL SUB-WEBMAIL CLIENT INTERBOX
        val myMessages = allMailMessages.filter { it.recipientEmail == activeEmailWebmail }
        var showComposerInWebmail by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Webmail Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.activeWebmailEmail.value = null }) {
                    Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Sistem Webmail", color = AccentCyan, fontSize = 11.sp)
                    Text(activeEmailWebmail!!, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Button(
                    onClick = { showComposerInWebmail = !showComposerInWebmail },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (showComposerInWebmail) "Inboks" else "Tulis E-mel", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            HorizontalDivider(color = LightGridLine)

            if (showComposerInWebmail) {
                // Email Compose form
                var composeTo by remember { mutableStateOf("") }
                var composeSub by remember { mutableStateOf("") }
                var composeBody by remember { mutableStateOf("") }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Tulis Surat Baru", color = Color.White, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = composeTo,
                        onValueChange = { composeTo = it },
                        label = { Text("Kepada (To)") },
                        placeholder = { Text("user@domain.com") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = composeSub,
                        onValueChange = { composeSub = it },
                        label = { Text("Subjek (Subject)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = composeBody,
                        onValueChange = { composeBody = it },
                        label = { Text("Kandungan Pesanan") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                    )

                    Button(
                        onClick = {
                            if (composeTo.isNotEmpty() && composeSub.isNotEmpty()) {
                                viewModel.sendMailMessage(composeTo, activeEmailWebmail!!, composeSub, composeBody)
                                showComposerInWebmail = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Hantar E-mel", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (activeReadMessage != null) {
                // READ SPECIFIC EMEL
                val df = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ROOT)
                val timeStr = df.format(Date(activeReadMessage!!.timestamp))
                
                Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Dari: ${activeReadMessage!!.sender}", color = AccentCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            IconButton(onClick = { viewModel.activeReadMessage.value = null }) {
                                Icon(Icons.Default.Close, "Close", tint = Color.LightGray)
                            }
                        }
                        
                        Text("Tarikh: $timeStr", color = Color.LightGray, fontSize = 11.sp)
                        Text(activeReadMessage!!.subject, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        
                        HorizontalDivider(color = LightGridLine)
                        
                        Text(
                            text = activeReadMessage!!.body,
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp)
                        )
                    }
                }
            } else {
                // LIST INBOX MESSAGES CARD
                if (myMessages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Tiada sebarang e-mel unread atau mesej masuk.", color = Color.LightGray)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(myMessages) { message ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CardSlate, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.markMailAsRead(message) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (message.isRead) Color.Transparent else AccentCyan)
                                )
                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(message.sender, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(message.subject, color = Color.LightGray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }

                                IconButton(onClick = { viewModel.deleteMailMessage(message) }) {
                                    Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        // MAIN CATALOG E-MAIL MANAGER ACCOUNTS SCREEN
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Pengurusan E-mel", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Urus peti surat domain & forwarding", fontSize = 12.sp, color = AccentCyan)
                }

                Button(
                    onClick = {
                        if (allDomains.isNotEmpty()) {
                            selectedDomainInput = allDomains.first().name
                        }
                        showMailCreatorDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Tambah", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            // Existing accounts scroll
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(allEmails) { mail ->
                    Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(mail.email, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Simpanan: ${mail.usageMb} MB / ${mail.quotaMb} MB", color = Color.LightGray, fontSize = 11.sp)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(
                                        onClick = { viewModel.selectEmailForWebmail(mail.email) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Log Masuk", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }

                                    IconButton(onClick = { viewModel.deleteEmail(mail) }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }

                            // Quota usage gauge
                            val quotaPct = (mail.usageMb / mail.quotaMb.toDouble()).coerceIn(0.0, 1.0).toFloat()
                            LinearProgressIndicator(
                                progress = { quotaPct },
                                color = if (quotaPct > 0.8f) Color.Red else AccentCyan,
                                trackColor = LightGridLine,
                                modifier = Modifier.fillMaxWidth().height(4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Create Mailbox accounts
    if (showMailCreatorDialog) {
        Dialog(onDismissRequest = { showMailCreatorDialog = false }) {
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Cipta Peti Surat Baru", color = Color.White, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = mailNameInput,
                        onValueChange = { mailNameInput = it },
                        label = { Text("ID E-mel (e.g. sales)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showMailCreatorDialog = false }) {
                            Text("Batal", color = Color.LightGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (mailNameInput.isNotEmpty()) {
                                    val full = if (selectedDomainInput.isEmpty()) "$mailNameInput@utama.com" else "$mailNameInput@$selectedDomainInput"
                                    viewModel.createEmail(full, 500)
                                    showMailCreatorDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan)
                        ) {
                            Text("Bina", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 6. DNS & DOMAINS MANAGER SCREEN (SSL & RECORD SYSTEM)
// ----------------------------------------------------
@Composable
fun DnsManagerScreen(
    allDomains: List<CPanelDomain>,
    allDnsRecords: List<CPanelDnsRecord>,
    viewModel: CPanelViewModel
) {
    val sslInstallingId by viewModel.sslInstallingDomainId.collectAsStateWithLifecycle()
    val sslLogs by viewModel.sslStatusLog.collectAsStateWithLifecycle()

    var showDomainCreator by remember { mutableStateOf(false) }
    var inputDomainName by remember { mutableStateOf("") }
    var inputDomainRoot by remember { mutableStateOf("/public_html") }

    var selectedDomainTab by remember { mutableStateOf("") }
    if (selectedDomainTab.isEmpty() && allDomains.isNotEmpty()) {
        selectedDomainTab = allDomains.first().name
    }

    var recordType by remember { mutableStateOf("A") }
    var recordName by remember { mutableStateOf("") }
    var recordValue by remember { mutableStateOf("") }

    if (sslInstallingId != null) {
        // LET'S ENCRYPT LOG DIALOG SCREEN
        Dialog(onDismissRequest = {}) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ServerDarkNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(320.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Sijil SSL Generator: Let's Encrypt", color = Color.White, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(color = AccentCyan, modifier = Modifier.fillMaxWidth())
                    
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black, RoundedCornerShape(4.dp))
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(sslLogs, color = TerminalGreen, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Domains & Pengurus DNS", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Pasang domain, edit DNS, autoinstall cert", fontSize = 12.sp, color = AccentCyan)
            }

            Button(
                onClick = { showDomainCreator = true },
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Setup", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Domain Catalog
        allDomains.forEach { dom ->
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(dom.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Root: ${dom.documentRoot}", color = Color.LightGray, fontSize = 12.sp)
                        }

                        IconButton(onClick = { viewModel.deleteDomain(dom) }) {
                            Icon(Icons.Default.Delete, "Delete", tint = Color.Red)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // SSL Status Label
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (dom.sslEnabled) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = "SSL Status",
                                tint = if (dom.sslEnabled) TerminalGreen else Color.Red,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (dom.sslEnabled) "SSL Aktif. Secure!" else "Tiada Sijil SSL",
                                color = if (dom.sslEnabled) TerminalGreen else Color.Red,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (!dom.sslEnabled) {
                            Button(
                                onClick = { viewModel.installSslCertificate(dom) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                                modifier = Modifier.height(30.dp),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("Pasang SSL Gratis", color = Color.White, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = LightGridLine, modifier = Modifier.padding(vertical = 4.dp))

        // SEGMENT 2: DNS RECORD MANAGER
        Text("Daftar Rekod DNS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)

        if (allDomains.isNotEmpty()) {
            // Dropdown tabs filtered
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allDomains.forEach { d ->
                    val select = selectedDomainTab == d.name
                    Box(
                        modifier = Modifier
                            .background(if (select) AccentCyan else LightGridLine, RoundedCornerShape(6.dp))
                            .clickable { selectedDomainTab = d.name }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(d.name, color = if (select) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // DNS Records listing
            val filteredRecords = allDnsRecords.filter { it.domain == selectedDomainTab }
            filteredRecords.forEach { rec ->
                Card(colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.6f))) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.background(Color(0xFF334155), RoundedCornerShape(4.dp)).padding(horizontal = 4.dp, vertical = 2.dp)) {
                                    Text(rec.type, color = AccentCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("${rec.name}.${rec.domain}", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 12.sp)
                            }
                            Text("Value: ${rec.value}", color = Color.LightGray, fontSize = 11.sp)
                        }

                        IconButton(onClick = { viewModel.removeDnsRecord(rec) }) {
                            Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Simple fast DNS Record Add Form
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tambah Rekod DNS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        // Record Type Select chips
                        listOf("A", "CNAME", "MX", "TXT").forEach { t ->
                            val active = recordType == t
                            Box(
                                modifier = Modifier
                                    .background(if (active) AccentCyan else LightGridLine, RoundedCornerShape(4.dp))
                                    .clickable { recordType = t }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .weight(1f)
                            ) {
                                Text(t, color = if (active) Color.Black else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = recordName,
                        onValueChange = { recordName = it },
                        label = { Text("Nama Rekod (e.g. www / @)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = recordValue,
                        onValueChange = { recordValue = it },
                        label = { Text("Value (IP / Alias)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (recordName.isNotEmpty() && recordValue.isNotEmpty()) {
                                viewModel.addDnsRecord(selectedDomainTab, recordName, recordType, recordValue)
                                recordName = ""
                                recordValue = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Rekod", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // Modal Create Domain Root Setup
    if (showDomainCreator) {
        Dialog(onDismissRequest = { showDomainCreator = false }) {
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tambah Domain / Subdomain", color = Color.White, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = inputDomainName,
                        onValueChange = { inputDomainName = it },
                        label = { Text("Nama Domain (e.g. portfolio.net)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputDomainRoot,
                        onValueChange = { inputDomainRoot = it },
                        label = { Text("Direktori Root Web (Document Root)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showDomainCreator = false }) {
                            Text("Batal", color = Color.LightGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (inputDomainName.isNotEmpty()) {
                                    viewModel.createDomain(inputDomainName, false, inputDomainRoot)
                                    showDomainCreator = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan)
                        ) {
                            Text("Tambah", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 7. GIT DEPLOYMENT SCREEN (SSH ACTION LOG COMPILER)
// ----------------------------------------------------
@Composable
fun GitDeployScreen(
    allDeployProjects: List<CPanelDeployProject>,
    allDomains: List<CPanelDomain>,
    viewModel: CPanelViewModel
) {
    val activeDeployingId by viewModel.activeDeployingId.collectAsStateWithLifecycle()
    val buildLogs by viewModel.deployLogs.collectAsStateWithLifecycle()

    var showProjectCreator by remember { mutableStateOf(false) }
    var inputProjName by remember { mutableStateOf("") }
    var inputGitRepo by remember { mutableStateOf("") }
    var inputBranch by remember { mutableStateOf("main") }
    var inputTargetDom by remember { mutableStateOf("") }

    if (activeDeployingId != null) {
        // TERMINAL BUNDLE DEPLOY COMPILING LOG VIEW
        Dialog(onDismissRequest = {}) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ServerDarkNavy),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(350.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Terminal Deploying Runner...", color = Color.White, fontWeight = FontWeight.Bold)
                    LinearProgressIndicator(color = AccentCyan, modifier = Modifier.fillMaxWidth())

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black, RoundedCornerShape(4.dp))
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(buildLogs, color = TerminalGreen, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Alat Deployment (Git Deploy)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Bina, bundle dan pasang terus dari GitHub/GitLab", fontSize = 12.sp, color = AccentCyan)
            }

            Button(
                onClick = {
                    if (allDomains.isNotEmpty()) {
                        inputTargetDom = allDomains.first().name
                    }
                    showProjectCreator = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Tambah", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Projects scrolling
        allDeployProjects.forEach { proj ->
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(proj.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Git Repo: ${proj.gitRepo}", color = Color.LightGray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        IconButton(onClick = { viewModel.removeDeployProject(proj) }) {
                            Icon(Icons.Default.Delete, "Delete", tint = Color.Red)
                        }
                    }

                    // Branch & mapping info status
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(modifier = Modifier.background(LightGridLine, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                            Text("branch: ${proj.branch}", color = AccentCyan, fontSize = 10.sp)
                        }
                        Box(modifier = Modifier.background(LightGridLine, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                            Text("domain: ${proj.targetDomain}", color = Color.White, fontSize = 10.sp)
                        }
                        Box(modifier = Modifier.background(if (proj.status == "Success") Color(0xFF065F46) else Color(0xFF991B1B), RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                            Text(proj.status, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Commit aktif: [${proj.currentCommit}]", color = Color.LightGray, fontSize = 12.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.triggerOneClickDeploy(proj) },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, "Deploy", tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Satu-Klik Deploy", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.rollbackDeployment(proj) },
                            colors = ButtonDefaults.buttonColors(containerColor = LightGridLine),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Rollback", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    // Modal Create Deployment project setting
    if (showProjectCreator) {
        Dialog(onDismissRequest = { showProjectCreator = false }) {
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Setup Integrasi Git Baru", color = Color.White, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = inputProjName,
                        onValueChange = { inputProjName = it },
                        label = { Text("Nama Projek") },
                        placeholder = { Text("Utama React App") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputGitRepo,
                        onValueChange = { inputGitRepo = it },
                        label = { Text("Git Repository URL") },
                        placeholder = { Text("https://github.com/usr/repo.git") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputBranch,
                        onValueChange = { inputBranch = it },
                        label = { Text("Branch") },
                        placeholder = { Text("main") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        TextButton(onClick = { showProjectCreator = false }) {
                            Text("Batal", color = Color.LightGray)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (inputProjName.isNotEmpty() && inputGitRepo.isNotEmpty()) {
                                    val fullDom = if (inputTargetDom.isEmpty()) "utama.com" else inputTargetDom
                                    viewModel.addNewProject(inputProjName, inputGitRepo, inputBranch, fullDom)
                                    showProjectCreator = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan)
                        ) {
                            Text("Bina", color = Color.Black)
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// 8. SECURITY & FIREWALL SCREEN (ANTIMALWARE SCANNER)
// ----------------------------------------------------
@Composable
fun SecurityManagerScreen(
    allFirewallRules: List<CPanelFirewallRule>,
    viewModel: CPanelViewModel
) {
    val scanStatus by viewModel.malwareScanStatus.collectAsStateWithLifecycle()
    val scanProgress by viewModel.malwareScannerProgress.collectAsStateWithLifecycle()
    val scannedFiles by viewModel.malwareScannedFiles.collectAsStateWithLifecycle()

    var firewallIp by remember { mutableStateOf("") }
    var firewallDesc by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text("Keselamatan & Firewall", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Imbas virus laman web, hadkan trafik IP khianat", fontSize = 12.sp, color = AccentCyan)
        }

        // SEGMENT 1: ANTIMALWARE SCANNER SUITE
        Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Imbasan Malware (Malware Scanner)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                
                // Status card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ServerDarkNavy, RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (scanStatus) {
                                            "Scanning" -> Color.Yellow
                                            "Clean" -> TerminalGreen
                                            "Threats Found" -> Color.Red
                                            else -> Color.Gray
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Status Sistem: ${
                                    when (scanStatus) {
                                        "Scanning" -> "Imbasan Berjalan... [${(scanProgress*100).roundToInt()}%]"
                                        "Clean" -> "Selamat. Sijil Sedia Bersih!"
                                        "Threats Found" -> "AMARAN: Fail Berbahaya Dijumpai!"
                                        else -> "Sedia Imbas"
                                    }
                                }",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (scanStatus == "Scanning") {
                            LinearProgressIndicator(progress = { scanProgress }, color = AccentCyan, modifier = Modifier.fillMaxWidth())
                            
                            // Last scanned path scrolling list
                            if (scannedFiles.isNotEmpty()) {
                                Text("Melakukan hashing sha256 fail: ${scannedFiles.last()}", color = Color.LightGray, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.executeMalwareScan() },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                        enabled = scanStatus != "Scanning",
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("Mulakan Imbasan", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    if (scanStatus != "Idle") {
                        Button(
                            onClick = { viewModel.resetMalwareScanner() },
                            colors = ButtonDefaults.buttonColors(containerColor = LightGridLine),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // SEGMENT 2: IP FIREWALL
        Card(colors = CardDefaults.cardColors(containerColor = CardSlate)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tambah Aturan Firewall", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                OutlinedTextField(
                    value = firewallIp,
                    onValueChange = { firewallIp = it },
                    label = { Text("Sekat IP Alamat (IP address)") },
                    placeholder = { Text("192.168.1.185") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = firewallDesc,
                    onValueChange = { firewallDesc = it },
                    label = { Text("Nota Sebab Penyekatan (Description)") },
                    placeholder = { Text("Spamming SMTP / Login brute-force") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = AccentCyan, unfocusedBorderColor = LightGridLine),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (firewallIp.isNotEmpty()) {
                            viewModel.createFirewallRule(firewallIp, firewallDesc)
                            firewallIp = ""
                            firewallDesc = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Kuatkuasakan Aturan", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Action Ruleset Table Lists
        Text("Daftar Aturan Akif (Firewall IP Rules)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        
        allFirewallRules.forEach { rule ->
            Card(colors = CardDefaults.cardColors(containerColor = CardSlate.copy(alpha = 0.6f))) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(if (rule.action == "BLOCK") Color.Red else TerminalGreen, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(rule.action, color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(rule.ipAddress, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        
                        if (rule.description.isNotEmpty()) {
                            Text(rule.description, color = Color.LightGray, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                        }
                    }

                    IconButton(onClick = { viewModel.removeFirewallRule(rule) }) {
                        Icon(Icons.Default.Delete, "Delete", tint = Color.Red)
                    }
                }
            }
        }
    }
}
