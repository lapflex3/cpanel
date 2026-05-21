package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.cpanel.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class CPanelScreen {
    DASHBOARD,
    FILE_MANAGER,
    WEBSITE_BUILDER,
    DATABASES,
    EMAIL,
    DNS,
    DEPLOY,
    SECURITY
}

class CPanelViewModel(application: Application) : AndroidViewModel(application) {

    private val db = CPanelDatabase.getDatabase(application)
    private val repository = CPanelRepository(db.cpanelDao())

    // Expose flows from db
    val allFiles = repository.allFiles.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allWebSites = repository.allWebSites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allDatabases = repository.allDatabases.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allDbUsers = repository.allDbUsers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allEmails = repository.allEmails.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allMailMessages = repository.allMailMessages.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allDomains = repository.allDomains.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allDnsRecords = repository.allDnsRecords.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allDeployProjects = repository.allDeployProjects.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allFirewallRules = repository.allFirewallRules.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allCPanelUsers = repository.allCPanelUsers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allSavedCards = repository.allSavedCards.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val monitoringConfig = repository.monitoringConfig.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CPanelMonitoringConfig())

    // Live Server Metrics
    val serverCpu = MutableStateFlow(24.5f)
    val serverRam = MutableStateFlow(42.1f)
    val serverBandwidth = MutableStateFlow(12.4f) // Mbps
    val serverDiskUsed = MutableStateFlow(16.8f) // GB used out of 100GB

    // UI state
    val currentScreen = MutableStateFlow(CPanelScreen.DASHBOARD)
    
    // File Manager State
    val currentFilePath = MutableStateFlow("") // root path
    val editingFile = MutableStateFlow<CPanelFile?>(null) // open for WYSIWYG or text editing
    val permissionsTargetFile = MutableStateFlow<CPanelFile?>(null) // file custom perms setting

    // Website Builder State
    val activeBuilderSite = MutableStateFlow<CPanelWebSite?>(null)

    // Email Webmail State
    val activeWebmailEmail = MutableStateFlow<String?>(null) // logged into webmail
    val activeReadMessage = MutableStateFlow<CPanelMailMessage?>(null)
    val composeEmailFrom = MutableStateFlow("")
    val composeEmailTo = MutableStateFlow("")
    val composeEmailSubject = MutableStateFlow("")
    val composeEmailBody = MutableStateFlow("")

    // Deployment state
    val activeDeployingId = MutableStateFlow<Int?>(null)
    val deployLogs = MutableStateFlow("")

    // Let's Encrypt SSL Installation Status
    val sslInstallingDomainId = MutableStateFlow<Int?>(null)
    val sslStatusLog = MutableStateFlow("")

    // Security Scanner State
    val malwareScanStatus = MutableStateFlow("Idle") // Idle, Scanning, Threats Found, Clean
    val malwareScannedFiles = MutableStateFlow<List<String>>(emptyList())
    val malwareScannerProgress = MutableStateFlow(0.0f)

    init {
        // Seeding database if empty on startup
        viewModelScope.launch {
            repository.seedMockDataIfEmpty()
        }

        // Live Simulated Server Stats tick
        viewModelScope.launch {
            while (true) {
                delay(2000L)
                serverCpu.value = (15f + Random.nextFloat() * 19f).coerceIn(10f, 95f)
                serverRam.value = (41f + Random.nextFloat() * 2f).coerceIn(5f, 100f)
                serverBandwidth.value = (2f + Random.nextFloat() * 28f).coerceIn(0.1f, 100f)
            }
        }
    }

    fun navigateTo(screen: CPanelScreen) {
        currentScreen.value = screen
        // Reset secondary screens action states to keep navigation predictable
        activeBuilderSite.value = null
        activeWebmailEmail.value = null
        activeReadMessage.value = null
    }

    // --- File Manager Operations ---
    fun openFolder(path: String) {
        currentFilePath.value = path
    }

    fun goBackParentFolder() {
        val path = currentFilePath.value
        if (path.isNotEmpty()) {
            val lastSlash = path.lastIndexOf('/')
            currentFilePath.value = if (lastSlash == -1) "" else path.substring(0, lastSlash)
        }
    }

    fun createNewFileOrFolder(name: String, isFolder: Boolean) {
        viewModelScope.launch {
            val path = currentFilePath.value
            val item = CPanelFile(
                name = name,
                path = path,
                isFolder = isFolder,
                permissions = if (isFolder) "0755" else "0644",
                sizeKb = if (isFolder) 4 else 0,
                content = if (isFolder) "" else "/* File baru dicreate melalui cPanel File Manager */"
            )
            repository.insertFile(item)
        }
    }

    fun saveFileContent(file: CPanelFile, content: String) {
        viewModelScope.launch {
            repository.updateFileContent(file.id, content)
            editingFile.value = null
        }
    }

    fun deleteFile(file: CPanelFile) {
        viewModelScope.launch {
            repository.deleteFile(file.id)
        }
    }

    fun updatePermissions(file: CPanelFile, perms: String) {
        viewModelScope.launch {
            repository.updateFilePermissions(file.id, perms)
            permissionsTargetFile.value = null
        }
    }

    // --- Website Builder Operations ---
    fun selectSiteForBuilder(site: CPanelWebSite) {
        activeBuilderSite.value = site
    }

    fun updateBuilderSite(site: CPanelWebSite) {
        viewModelScope.launch {
            repository.insertWebSite(site)
            // Synchronize with File Manager index.html
            val templateHtml = generateTemplateHtml(site)
            val filesList = allFiles.value
            val indexFile = filesList.find { it.name == "index.html" && it.path == "public_html" }
            if (indexFile != null) {
                repository.updateFileContent(indexFile.id, templateHtml)
            } else {
                repository.insertFile(
                    CPanelFile(
                        name = "index.html",
                        path = "public_html",
                        content = templateHtml,
                        permissions = "0755"
                    )
                )
            }
            activeBuilderSite.value = site
        }
    }

    private fun generateTemplateHtml(site: CPanelWebSite): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>${site.title}</title>
                <style>
                    body {
                        font-family: Arial, sans-serif;
                        background-color: #fafafa;
                        color: #333;
                        margin: 0;
                        padding: 0;
                    }
                    nav {
                        background-color: ${site.accentColor};
                        color: white;
                        padding: 15px;
                        text-align: center;
                    }
                    .hero {
                        background-color: #eef2f3;
                        padding: 40px 20px;
                        text-align: center;
                        border-bottom: 3px solid ${site.accentColor};
                    }
                    .content {
                        max-width: 800px;
                        margin: 30px auto;
                        padding: 20px;
                        background: white;
                        box-shadow: 0 4px 6px rgba(0,0,0,0.1);
                        border-radius: 8px;
                    }
                </style>
            </head>
            <body>
                <nav><h2>${site.title} [${site.template}]</h2></nav>
                <div class="hero">
                    <h1>${site.heroText}</h1>
                </div>
                <div class="content">
                    <p>${site.bodyText}</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    // --- Webmail & Email Operations ---
    fun createEmail(address: String, quota: Int) {
        viewModelScope.launch {
            val fullEmail = if (address.contains("@")) address else "$address@utama.com"
            repository.insertEmail(CPanelEmail(email = fullEmail, quotaMb = quota))
        }
    }

    fun deleteEmail(email: CPanelEmail) {
        viewModelScope.launch {
            repository.deleteEmail(email.id)
        }
    }

    fun updateEmailConfig(email: CPanelEmail, forward: String?, auto: String?, spam: Boolean) {
        viewModelScope.launch {
            repository.updateEmailConfig(email.id, forward, auto, spam)
        }
    }

    fun selectEmailForWebmail(emailAddress: String) {
        activeWebmailEmail.value = emailAddress
        activeReadMessage.value = null
        composeEmailFrom.value = emailAddress
    }

    fun sendMailMessage(recipient: String, sender: String, sub: String, body: String) {
        viewModelScope.launch {
            val msg = CPanelMailMessage(
                recipientEmail = recipient,
                sender = sender,
                subject = sub,
                body = body
            )
            repository.insertMailMessage(msg)
            // Clear composer inputs
            composeEmailTo.value = ""
            composeEmailSubject.value = ""
            composeEmailBody.value = ""
            activeReadMessage.value = null
        }
    }

    fun markMailAsRead(message: CPanelMailMessage) {
        viewModelScope.launch {
            repository.markMailAsRead(message.id)
            activeReadMessage.value = message.copy(isRead = true)
        }
    }

    fun deleteMailMessage(msg: CPanelMailMessage) {
        viewModelScope.launch {
            repository.deleteMailMessage(msg.id)
            activeReadMessage.value = null
        }
    }

    // --- Database Operations ---
    fun createDatabase(name: String, type: String) {
        viewModelScope.launch {
            repository.insertDatabase(CPanelSqlDatabase(name = name, type = type))
        }
    }

    fun deleteDatabase(db: CPanelSqlDatabase) {
        viewModelScope.launch {
            repository.deleteDatabase(db.id)
        }
    }

    fun createDbUser(username: String) {
        viewModelScope.launch {
            repository.insertDbUser(CPanelDbUser(username = username))
        }
    }

    fun deleteDbUser(user: CPanelDbUser) {
        viewModelScope.launch {
            repository.deleteDbUser(user.id)
        }
    }

    fun assignUserToDatabase(database: CPanelSqlDatabase, username: String?) {
        viewModelScope.launch {
            repository.assignUserToDb(database.id, username)
        }
    }

    // --- Domain & DNS Operations ---
    fun createDomain(name: String, isSubdomain: Boolean, documentRoot: String) {
        viewModelScope.launch {
            val root = if (documentRoot.isEmpty()) "/public_html" else documentRoot
            repository.insertDomain(CPanelDomain(name = name, isSubdomain = isSubdomain, documentRoot = root))
            // Auto add an A record for standard DNS pointing
            repository.insertDnsRecord(CPanelDnsRecord(domain = name, name = "@", type = "A", value = "192.168.10.50"))
        }
    }

    fun deleteDomain(domain: CPanelDomain) {
        viewModelScope.launch {
            repository.deleteDomain(domain.id)
        }
    }

    fun installSslCertificate(domain: CPanelDomain) {
        val domainId = domain.id
        sslInstallingDomainId.value = domainId
        sslStatusLog.value = "Memulakan Let's Encrypt (Certbot)...\n"
        
        viewModelScope.launch {
            delay(1000L)
            sslStatusLog.value += "Menghubungi pingback server Let's Encrypt...\n"
            delay(1200L)
            sslStatusLog.value += "Melakukan verifikasi DNS ACME challenge...\n"
            delay(1500L)
            sslStatusLog.value += "Penulis Sijil mengesahkan domain: ${domain.name}\n"
            delay(1000L)
            sslStatusLog.value += "Menjana pasangan kekunci RSA 2048-bit...\n"
            delay(1200L)
            sslStatusLog.value += "Menulis sijil penuh fullchain.pem & privkey.pem...\n"
            delay(800L)
            sslStatusLog.value += "Memasang sijil ke pelayan reverse proxy Nginx...\n"
            delay(500L)
            sslStatusLog.value += "Berjaya! Sijil Let's Encrypt berkuat kuasa serta-merta."
            delay(1000L)
            
            repository.updateDomainSsl(domainId, true, System.currentTimeMillis() + 86400000L * 90)
            sslInstallingDomainId.value = null
        }
    }

    fun addDnsRecord(domain: String, name: String, type: String, value: String) {
        viewModelScope.launch {
            repository.insertDnsRecord(CPanelDnsRecord(domain = domain, name = name, type = type, value = value))
        }
    }

    fun removeDnsRecord(record: CPanelDnsRecord) {
        viewModelScope.launch {
            repository.deleteDnsRecord(record.id)
        }
    }

    // --- Deployment Operations ---
    fun addNewProject(name: String, git: String, branch: String, domain: String) {
        viewModelScope.launch {
            repository.insertDeployProject(
                CPanelDeployProject(
                    name = name,
                    gitRepo = git,
                    branch = branch,
                    targetDomain = domain
                )
            )
        }
    }

    fun triggerOneClickDeploy(proj: CPanelDeployProject) {
        activeDeployingId.value = proj.id
        deployLogs.value = "Memulakan deployment proses untuk: ${proj.name}...\n"
        
        viewModelScope.launch {
            delay(800L)
            deployLogs.value += "git pull origin ${proj.branch}...\n"
            delay(1000L)
            deployLogs.value += "Menerima 4 fail baru dari git repo...\n"
            delay(1200L)
            deployLogs.value += "Menjalankan binaan npm run build (Vite/React)...\n"
            delay(1800L)
            deployLogs.value += "Vite v5.2.0 building for production...\n"
            deployLogs.value += "✓ 28 modules transformed...\n"
            deployLogs.value += "✓ dist/assets/index-B341a9.js  142.3 kB\n"
            deployLogs.value += "✓ dist/assets/index-C8a91b.css   18.5 kB\n"
            delay(1000L)
            deployLogs.value += "Memadam fail lama di di direktori ${proj.targetDomain}/public_html...\n"
            delay(800L)
            deployLogs.value += "Memindahkan fail statik binaan baru ke root...\n"
            delay(1000L)
            deployLogs.value += "Menetapkan kebenaran fail (chmod 0755)...\n"
            delay(500L)
            deployLogs.value += "Menghidupkan semula bekas kontena pelayan Nginx...\n"
            deployLogs.value += "DEPLOYMENT SELESAI DENGAN JAYANYA!"
            
            val randomCommit = "c" + Random.nextInt(100000, 999999).toString(16)
            repository.updateDeployStatus(
                proj.id,
                "Success",
                deployLogs.value,
                System.currentTimeMillis(),
                randomCommit
            )
            // Inject index.html in files representing updated build
            val filesList = allFiles.value
            val indexFile = filesList.find { it.name == "index.html" && it.path == "public_html" }
            if (indexFile != null) {
                repository.updateFileContent(
                    indexFile.id,
                    """
                        <!DOCTYPE html>
                        <html>
                        <head>
                            <title>Deployed Website: ${proj.name}</title>
                        </head>
                        <body style="background:#121212; color:#00ffcc; text-align:center; font-family:sans-serif; padding-top:100px;">
                            <h1>Deploy Berjaya!</h1>
                            <p>Dihantar terus dari Git repo: <b>${proj.gitRepo}</b></p>
                            <p>Commit terkini: [${randomCommit}]</p>
                        </body>
                        </html>
                    """.trimIndent()
                )
            }
            delay(1000L)
            activeDeployingId.value = null
        }
    }

    fun rollbackDeployment(proj: CPanelDeployProject) {
        viewModelScope.launch {
            val logText = "Memulakan rollback git ke keadaan commit sebelumnya...\nRollback selesai."
            repository.updateDeployStatus(proj.id, "Success", logText, System.currentTimeMillis(), "Prev-Commit")
        }
    }

    fun removeDeployProject(proj: CPanelDeployProject) {
        viewModelScope.launch {
            repository.deleteDeployProject(proj.id)
        }
    }

    // --- Security & Scanner ---
    fun executeMalwareScan() {
        malwareScanStatus.value = "Scanning"
        malwareScannerProgress.value = 0.0f
        val list = mutableListOf<String>()
        malwareScannedFiles.value = list
        
        viewModelScope.launch {
            val filesToScan = listOf(
                "public_html/index.html",
                "public_html/css/style.css",
                "public_html/robots.txt",
                "public_html/js/script.js",
                "logs/error.log",
                "etc/nginx/nginx.conf",
                "usr/sbin/php-fpm",
                "var/mail/admin"
            )
            for (idx in filesToScan.indices) {
                delay(600L)
                val f = filesToScan[idx]
                list.add(f)
                malwareScannedFiles.value = list.toList()
                malwareScannerProgress.value = (idx + 1) / filesToScan.size.toFloat()
            }
            
            // Check if any custom uploaded malware exists
            val filesList = allFiles.value
            val badWordFile = filesList.find { it.content.contains("eval(") || it.content.contains("shell_exec") || it.content.contains("base64_decode") }
            if (badWordFile != null) {
                malwareScanStatus.value = "Threats Found"
            } else {
                malwareScanStatus.value = "Clean"
            }
        }
    }

    fun resetMalwareScanner() {
        malwareScanStatus.value = "Idle"
        malwareScannedFiles.value = emptyList()
        malwareScannerProgress.value = 0.0f
    }

    fun createFirewallRule(ip: String, desc: String, action: String = "BLOCK") {
        viewModelScope.launch {
            repository.insertFirewallRule(CPanelFirewallRule(ipAddress = ip, action = action, description = desc))
        }
    }

    fun removeFirewallRule(rule: CPanelFirewallRule) {
        viewModelScope.launch {
            repository.deleteFirewallRule(rule.id)
        }
    }

    // --- USER PROFILE & ROLE OPERATIONS ---
    fun createUser(username: String, email: String, role: String, privileges: List<String>) {
        viewModelScope.launch {
            val privilegesStr = privileges.joinToString(",")
            val newUser = CPanelUser(
                username = username,
                email = email,
                role = role,
                privilegesJson = privilegesStr
            )
            repository.insertCPanelUser(newUser)
        }
    }

    fun deleteUser(userId: Int) {
        viewModelScope.launch {
            repository.deleteCPanelUser(userId)
        }
    }

    fun updateCPanelUserPerms(user: CPanelUser, newPrivileges: List<String>) {
        viewModelScope.launch {
            val updated = user.copy(privilegesJson = newPrivileges.joinToString(","))
            repository.insertCPanelUser(updated)
        }
    }

    // --- CREDIT/DEBIT CARD ACTIONS ---
    fun saveCard(cardholderName: String, cardNumber: String, expiryDate: String, cvc: String, cardType: String) {
        viewModelScope.launch {
            // Mask card number for security display, e.g., 4111 2222 3333 4444 -> 4111 **** **** 4444
            val rawNum = cardNumber.replace(" ", "")
            val formatted = if (rawNum.length >= 16) {
                rawNum.substring(0, 4) + " **** **** " + rawNum.substring(12)
            } else {
                cardNumber
            }
            val newCard = CPanelSavedCard(
                cardholderName = cardholderName,
                cardNumber = formatted,
                expiryDate = expiryDate,
                cvc = cvc,
                cardType = cardType
            )
            repository.insertSavedCard(newCard)
        }
    }

    fun deleteSavedCard(cardId: Int) {
        viewModelScope.launch {
            repository.deleteSavedCard(cardId)
        }
    }

    // --- SYSTEM MONITORING CONFIG ACTIONS ---
    fun saveMonitoringConfig(
        cpuThreshold: Int,
        ramThreshold: Int,
        notificationEmail: String,
        channelWebmail: Boolean,
        channelTelegram: Boolean,
        channelSms: Boolean,
        nginxAlert: Boolean,
        mysqlAlert: Boolean
    ) {
        viewModelScope.launch {
            val updatedConfig = CPanelMonitoringConfig(
                id = 1,
                cpuThreshold = cpuThreshold,
                ramThreshold = ramThreshold,
                notificationEmail = notificationEmail,
                channelWebmail = channelWebmail,
                channelTelegram = channelTelegram,
                channelSms = channelSms,
                nginxAlert = nginxAlert,
                mysqlAlert = mysqlAlert
            )
            repository.insertMonitoringConfig(updatedConfig)
        }
    }
}

class CPanelViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CPanelViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CPanelViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
