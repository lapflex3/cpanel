package com.example.data.cpanel

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CPanelRepository(private val dao: CPanelDao) {

    // Expose all data reactively as flows
    val allFiles: Flow<List<CPanelFile>> = dao.getAllFilesFlow()
    val allWebSites: Flow<List<CPanelWebSite>> = dao.getAllWebSitesFlow()
    val allDatabases: Flow<List<CPanelSqlDatabase>> = dao.getAllDatabasesFlow()
    val allDbUsers: Flow<List<CPanelDbUser>> = dao.getAllDbUsersFlow()
    val allEmails: Flow<List<CPanelEmail>> = dao.getAllEmailsFlow()
    val allMailMessages: Flow<List<CPanelMailMessage>> = dao.getAllMailMessagesFlow()
    val allDomains: Flow<List<CPanelDomain>> = dao.getAllDomainsFlow()
    val allDnsRecords: Flow<List<CPanelDnsRecord>> = dao.getAllDnsRecordsFlow()
    val allDeployProjects: Flow<List<CPanelDeployProject>> = dao.getAllDeployProjectsFlow()
    val allFirewallRules: Flow<List<CPanelFirewallRule>> = dao.getAllFirewallRulesFlow()
    val allCPanelUsers: Flow<List<CPanelUser>> = dao.getAllUsersFlow()
    val allSavedCards: Flow<List<CPanelSavedCard>> = dao.getAllSavedCardsFlow()
    val monitoringConfig: Flow<CPanelMonitoringConfig?> = dao.getMonitoringConfigFlow()

    // File Operations
    suspend fun insertFile(file: CPanelFile) = withContext(Dispatchers.IO) {
        dao.insertFile(file)
    }

    suspend fun deleteFile(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteFileById(id)
    }

    suspend fun updateFileContent(id: Int, content: String) = withContext(Dispatchers.IO) {
        val sizeKb = content.toByteArray().size / 1024 + 1
        dao.updateFileContent(id, content, sizeKb, System.currentTimeMillis())
    }

    suspend fun updateFilePermissions(id: Int, perms: String) = withContext(Dispatchers.IO) {
        dao.updateFilePermissions(id, perms)
    }

    // Website Operations
    suspend fun insertWebSite(site: CPanelWebSite) = withContext(Dispatchers.IO) {
        dao.insertWebSite(site)
    }

    suspend fun deleteWebSite(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteWebSiteById(id)
    }

    // Database & User Operations
    suspend fun insertDatabase(db: CPanelSqlDatabase) = withContext(Dispatchers.IO) {
        dao.insertDatabase(db)
    }

    suspend fun deleteDatabase(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteDatabaseById(id)
    }

    suspend fun assignUserToDb(dbId: Int, username: String?) = withContext(Dispatchers.IO) {
        dao.assignUserToDb(dbId, username)
    }

    suspend fun insertDbUser(user: CPanelDbUser) = withContext(Dispatchers.IO) {
        dao.insertDbUser(user)
    }

    suspend fun deleteDbUser(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteDbUserById(id)
    }

    // Email Operations
    suspend fun insertEmail(email: CPanelEmail) = withContext(Dispatchers.IO) {
        dao.insertEmail(email)
    }

    suspend fun deleteEmail(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteEmailById(id)
    }

    suspend fun updateEmailConfig(id: Int, forward: String?, auto: String?, spam: Boolean) = withContext(Dispatchers.IO) {
        dao.updateEmailConfig(id, forward, auto, spam)
    }

    fun getMailMessagesForEmail(email: String): Flow<List<CPanelMailMessage>> {
        return dao.getMailMessagesForEmailFlow(email)
    }

    suspend fun insertMailMessage(msg: CPanelMailMessage) = withContext(Dispatchers.IO) {
        dao.insertMailMessage(msg)
    }

    suspend fun markMailAsRead(id: Int) = withContext(Dispatchers.IO) {
        dao.markMailAsRead(id)
    }

    suspend fun deleteMailMessage(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteMailMessageById(id)
    }

    // Domains & DNS
    suspend fun insertDomain(dom: CPanelDomain) = withContext(Dispatchers.IO) {
        dao.insertDomain(dom)
    }

    suspend fun deleteDomain(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteDomainById(id)
    }

    suspend fun updateDomainSsl(id: Int, ssl: Boolean, expiry: Long) = withContext(Dispatchers.IO) {
        dao.updateDomainSsl(id, ssl, expiry)
    }

    suspend fun insertDnsRecord(record: CPanelDnsRecord) = withContext(Dispatchers.IO) {
        dao.insertDnsRecord(record)
    }

    suspend fun deleteDnsRecord(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteDnsRecordById(id)
    }

    // Deployment projects
    suspend fun insertDeployProject(proj: CPanelDeployProject) = withContext(Dispatchers.IO) {
        dao.insertDeployProject(proj)
    }

    suspend fun deleteDeployProject(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteDeployProjectById(id)
    }

    suspend fun updateDeployStatus(id: Int, status: String, logs: String, timestamp: Long, commit: String) = withContext(Dispatchers.IO) {
        dao.updateDeployStatus(id, status, logs, timestamp, commit)
    }

    // Firewall
    suspend fun insertFirewallRule(rule: CPanelFirewallRule) = withContext(Dispatchers.IO) {
        dao.insertFirewallRule(rule)
    }

    suspend fun deleteFirewallRule(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteFirewallRuleById(id)
    }

    // Custom Roles, Users and Permissions Operations
    suspend fun insertCPanelUser(user: CPanelUser) = withContext(Dispatchers.IO) {
        dao.insertUser(user)
    }

    suspend fun deleteCPanelUser(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteUserById(id)
    }

    // Saved Cards & Payment Systems
    suspend fun insertSavedCard(card: CPanelSavedCard) = withContext(Dispatchers.IO) {
        dao.insertSavedCard(card)
    }

    suspend fun deleteSavedCard(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteSavedCardById(id)
    }

    // Monitoring Configuration
    suspend fun insertMonitoringConfig(config: CPanelMonitoringConfig) = withContext(Dispatchers.IO) {
        dao.insertMonitoringConfig(config)
    }

    // --- POPULATE MOCK DATA SEED ---
    suspend fun seedMockDataIfEmpty() = withContext(Dispatchers.IO) {
        val existingDomains = dao.getAllDomainsFlow().first()
        if (existingDomains.isEmpty()) {
            // Seed Domains
            val dom1 = CPanelDomain(name = "utama.com", sslEnabled = true, sslExpiry = System.currentTimeMillis() + 86400000L * 90)
            val dom2 = CPanelDomain(name = "kedai.com", sslEnabled = false)
            val dom3 = CPanelDomain(name = "portfolio.net", sslEnabled = true, sslExpiry = System.currentTimeMillis() + 86400000L * 15)
            dao.insertDomain(dom1)
            dao.insertDomain(dom2)
            dao.insertDomain(dom3)

            // Seed Files
            val defaultFiles = listOf(
                CPanelFile(name = "public_html", path = "", isFolder = true),
                CPanelFile(name = "logs", path = "", isFolder = true),
                CPanelFile(name = "mail", path = "", isFolder = true),
                
                CPanelFile(name = "index.html", path = "public_html", content = """
                    <!DOCTYPE html>
                    <html lang="ms">
                    <head>
                        <meta charset="UTF-8">
                        <title>Selamat Datang ke website utama!  </title>
                        <link rel="stylesheet" href="css/style.css">
                    </head>
                    <body>
                        <header>
                            <h1>Utama.com Sedia Digunakan</h1>
                        </header>
                        <main>
                            <p>Laman web ini berjaya dicreate dan dihostkan menggunakan mobil cPanel Admin.</p>
                            <button id="btn">Tekan Saya</button>
                        </main>
                        <footer>
                            <p>© 2026 Utama Ltd</p>
                        </footer>
                    </body>
                    </html>
                """.trimIndent(), permissions = "0755", sizeKb = 2),
                
                CPanelFile(name = "css", path = "public_html", isFolder = true),
                CPanelFile(name = "style.css", path = "public_html/css", content = """
                    body {
                        background-color: #f0f4f8;
                        color: #333333;
                        font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                        margin: 0;
                        padding: 20px;
                        text-align: center;
                    }
                    header {
                        background: linear-gradient(135deg, #FF1493, #7B68EE);
                        color: white;
                        padding: 15px;
                        border-radius: 10px;
                    }
                """.trimIndent(), permissions = "0644", sizeKb = 1),
                
                CPanelFile(name = "robots.txt", path = "public_html", content = "User-agent: *\nDisallow: /logs/", permissions = "0644"),
                CPanelFile(name = "error.log", path = "logs", content = "[2026-05-21 02:40:11] WebServer listening on: PORT 80\n[2026-05-21 04:11:05] PHP Warning: session_start() has been disabled for safety", permissions = "0600")
            )
            for (f in defaultFiles) {
                dao.insertFile(f)
            }

            // Seed Websites Builders list
            val site1 = CPanelWebSite(
                domain = "utama.com",
                title = "Blog Utama",
                template = "Blog",
                heroText = "Idea & Catatan Kehidupan Seharian",
                bodyText = "Artikel terbaru: Kepintaran Buatan dalam Industri Tempatan, Rahsia Menulis Kod Bersih.",
                isPublished = true
            )
            val site2 = CPanelWebSite(
                domain = "kedai.com",
                title = "Kedai Elektronik",
                template = "E-Commerce",
                heroText = "Gadget & Telefon Pintar dengan Harga Berpatutan!",
                bodyText = "Produk Unggulan: Telefon Pro 12x, Jam Tangan Pintar Fit v4, Pengecas Pantas Gallium 65W.",
                isPublished = false
            )
            dao.insertWebSite(site1)
            dao.insertWebSite(site2)

            // Seed Databases & Users
            dao.insertDatabase(CPanelSqlDatabase(name = "utama_wpdb", type = "MySQL", assignedUser = "utama_wpusr", sizeMb = 4.2))
            dao.insertDatabase(CPanelSqlDatabase(name = "kedai_kedaidb", type = "MySQL", assignedUser = null, sizeMb = 18.5))
            dao.insertDatabase(CPanelSqlDatabase(name = "analytics_postgres", type = "PostgreSQL", assignedUser = "analytics_usr", sizeMb = 1.1))

            dao.insertDbUser(CPanelDbUser(username = "utama_wpusr"))
            dao.insertDbUser(CPanelDbUser(username = "analytics_usr"))
            dao.insertDbUser(CPanelDbUser(username = "admin_master"))

            // Seed Email Accounts
            dao.insertEmail(CPanelEmail(email = "admin@utama.com", usageMb = 12.4, quotaMb = 1000))
            dao.insertEmail(CPanelEmail(email = "info@kedai.com", usageMb = 45.1, quotaMb = 500))
            dao.insertEmail(CPanelEmail(email = "bantuan@portfolio.net", usageMb = 0.0, quotaMb = 250))

            // Seed Webmail messages
            val mails = listOf(
                CPanelMailMessage(
                    recipientEmail = "admin@utama.com",
                    sender = "cpanel-support@cpanel.net",
                    subject = "Selamat Datang Ke cPanel Pro!",
                    body = "Akaun pengehosan mudah alih anda untuk utama.com sedia digunakan. Gunakan dashboard ini untuk deploy website dari GitHub, configure email, manage database serta file explorer.",
                    timestamp = System.currentTimeMillis() - 3600000L * 4
                ),
                CPanelMailMessage(
                    recipientEmail = "admin@utama.com",
                    sender = "letsencrypt-bot@letsencrypt.org",
                    subject = "Sijil SSL Diaktifkan untuk domain utama.com",
                    body = "Butiran Sijil Let's Encrypt:\n- Domain: utama.com\n- Expiry: 90 hari akan datang\n- Sijil baru dipasang secara automatik pada server reverse proxy Nginx anda. Tiada tindakan diperlukan.",
                    timestamp = System.currentTimeMillis() - 3600000L * 2
                ),
                CPanelMailMessage(
                    recipientEmail = "info@kedai.com",
                    sender = "github-actions@github.com",
                    subject = "Deploy Selesai: kedai_v1.0.4",
                    body = "Branch: main\nCommit: b3f2a1 (Fix shopping cart responsiveness)\nLogs:\n- npm run build completed.\n- Assets compression complete.\n- Pushed to staging.\n- Server reload success.",
                    timestamp = System.currentTimeMillis() - 1200000L
                )
            )
            for (m in mails) {
                dao.insertMailMessage(m)
            }

            // Seed DNS records
            val records = listOf(
                CPanelDnsRecord(domain = "utama.com", name = "@", type = "A", value = "192.168.10.50"),
                CPanelDnsRecord(domain = "utama.com", name = "www", type = "CNAME", value = "utama.com"),
                CPanelDnsRecord(domain = "utama.com", name = "@", type = "MX", value = "mail.utama.com"),
                CPanelDnsRecord(domain = "utama.com", name = "mail", type = "A", value = "192.168.10.55"),
                CPanelDnsRecord(domain = "kedai.com", name = "@", type = "A", value = "192.168.10.60"),
                CPanelDnsRecord(domain = "portfolio.net", name = "@", type = "A", value = "192.168.10.70")
            )
            for (r in records) {
                dao.insertDnsRecord(r)
            }

            // Seed Deploy Configs
            dao.insertDeployProject(
                CPanelDeployProject(
                    name = "Utama Blog Static",
                    gitRepo = "https://github.com/laptoprazif/utama-blog.git",
                    branch = "main",
                    targetDomain = "utama.com",
                    status = "Success",
                    logs = "Deploy triggered on 2026-05-21\nCloning into workspace...\nBundling static page...\nMoving files to /public_html/\nStatic build successfully published!",
                    lastDeployTime = System.currentTimeMillis() - 7200000L,
                    currentCommit = "4a1d52e"
                )
            )

            // Seed Firewall rules
            dao.insertFirewallRule(CPanelFirewallRule(ipAddress = "192.168.1.100", action = "BLOCK", description = "Serangan bruteforce berulang pada PORT 22"))
            dao.insertFirewallRule(CPanelFirewallRule(ipAddress = "8.8.8.8", action = "ALLOW", description = "DNS whitelisted Google servers"))

            // Seed App Users & Roles (Management System)
            dao.insertUser(CPanelUser(username = "razif_admin", email = "nikrazif@nasadef.com.my", role = "Admin", privilegesJson = "read_files,edit_files,manage_db,create_dns,manage_ssl,git_deploy,full_access"))
            dao.insertUser(CPanelUser(username = "kamal_web", email = "kamal@portfolio.net", role = "Webmaster", privilegesJson = "read_files,edit_files,git_deploy,manage_ssl"))
            dao.insertUser(CPanelUser(username = "salman_db", email = "salman@kedai.com", role = "Database Manager", privilegesJson = "manage_db"))
            dao.insertUser(CPanelUser(username = "guest_monitor", email = "guest@utama.com", role = "Guest", privilegesJson = "read_files"))

            // Seed Saved Debit/Credit Cards
            dao.insertSavedCard(CPanelSavedCard(cardholderName = "Laptop Razif", cardNumber = "4152 **** **** 9012", expiryDate = "12/28", cvc = "123", cardType = "Visa"))
            dao.insertSavedCard(CPanelSavedCard(cardholderName = "Kamal Ariffin", cardNumber = "5234 **** **** 3456", expiryDate = "05/27", cvc = "456", cardType = "Mastercard"))

            // Seed default Monitoring configuration
            dao.insertMonitoringConfig(CPanelMonitoringConfig(
                cpuThreshold = 80,
                ramThreshold = 85,
                notificationEmail = "nikrazif@nasadef.com.my",
                channelWebmail = true,
                channelTelegram = false,
                channelSms = false,
                nginxAlert = true,
                mysqlAlert = true
            ))
        }
    }
}
