package com.example.data.cpanel

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CPanelDao {

    // --- FILE MANAGER ---
    @Query("SELECT * FROM cpanel_files ORDER BY isFolder DESC, name ASC")
    fun getAllFilesFlow(): Flow<List<CPanelFile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: CPanelFile)

    @Query("DELETE FROM cpanel_files WHERE id = :id")
    suspend fun deleteFileById(id: Int)

    @Query("UPDATE cpanel_files SET content = :content, sizeKb = :sizeKb, modifiedTime = :timestamp WHERE id = :id")
    suspend fun updateFileContent(id: Int, content: String, sizeKb: Int, timestamp: Long)

    @Query("UPDATE cpanel_files SET permissions = :perms WHERE id = :id")
    suspend fun updateFilePermissions(id: Int, perms: String)


    // --- WEBSITE BUILDER ---
    @Query("SELECT * FROM cpanel_websites ORDER BY id DESC")
    fun getAllWebSitesFlow(): Flow<List<CPanelWebSite>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWebSite(site: CPanelWebSite)

    @Query("DELETE FROM cpanel_websites WHERE id = :id")
    suspend fun deleteWebSiteById(id: Int)


    // --- DATABASE MANAGEMENT ---
    @Query("SELECT * FROM cpanel_databases ORDER BY createdTime DESC")
    fun getAllDatabasesFlow(): Flow<List<CPanelSqlDatabase>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDatabase(db: CPanelSqlDatabase)

    @Query("DELETE FROM cpanel_databases WHERE id = :id")
    suspend fun deleteDatabaseById(id: Int)

    @Query("UPDATE cpanel_databases SET assignedUser = :dbUser WHERE id = :id")
    suspend fun assignUserToDb(id: Int, dbUser: String?)

    @Query("SELECT * FROM cpanel_db_users ORDER BY createdTime DESC")
    fun getAllDbUsersFlow(): Flow<List<CPanelDbUser>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDbUser(user: CPanelDbUser)

    @Query("DELETE FROM cpanel_db_users WHERE id = :id")
    suspend fun deleteDbUserById(id: Int)


    // --- EMAIL MANAGEMENT ---
    @Query("SELECT * FROM cpanel_emails ORDER BY email ASC")
    fun getAllEmailsFlow(): Flow<List<CPanelEmail>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmail(email: CPanelEmail)

    @Query("DELETE FROM cpanel_emails WHERE id = :id")
    suspend fun deleteEmailById(id: Int)

    @Query("UPDATE cpanel_emails SET forwardTo = :forward, autoResponse = :auto, spamFilterEnabled = :spam WHERE id = :id")
    suspend fun updateEmailConfig(id: Int, forward: String?, auto: String?, spam: Boolean)

    @Query("SELECT * FROM cpanel_mail_messages ORDER BY timestamp DESC")
    fun getAllMailMessagesFlow(): Flow<List<CPanelMailMessage>>

    @Query("SELECT * FROM cpanel_mail_messages WHERE recipientEmail = :email ORDER BY timestamp DESC")
    fun getMailMessagesForEmailFlow(email: String): Flow<List<CPanelMailMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMailMessage(msg: CPanelMailMessage)

    @Query("UPDATE cpanel_mail_messages SET isRead = 1 WHERE id = :id")
    suspend fun markMailAsRead(id: Int)

    @Query("DELETE FROM cpanel_mail_messages WHERE id = :id")
    suspend fun deleteMailMessageById(id: Int)


    // --- DNS & DOMAINS ---
    @Query("SELECT * FROM cpanel_domains ORDER BY name ASC")
    fun getAllDomainsFlow(): Flow<List<CPanelDomain>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDomain(dom: CPanelDomain)

    @Query("DELETE FROM cpanel_domains WHERE id = :id")
    suspend fun deleteDomainById(id: Int)

    @Query("UPDATE cpanel_domains SET sslEnabled = :ssl, sslExpiry = :expiry WHERE id = :id")
    suspend fun updateDomainSsl(id: Int, ssl: Boolean, expiry: Long)

    @Query("SELECT * FROM cpanel_dns_records ORDER BY domain ASC, type ASC")
    fun getAllDnsRecordsFlow(): Flow<List<CPanelDnsRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDnsRecord(record: CPanelDnsRecord)

    @Query("DELETE FROM cpanel_dns_records WHERE id = :id")
    suspend fun deleteDnsRecordById(id: Int)


    // --- DEPLOYMENT TOOLS ---
    @Query("SELECT * FROM cpanel_deploy_projects ORDER BY id DESC")
    fun getAllDeployProjectsFlow(): Flow<List<CPanelDeployProject>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeployProject(proj: CPanelDeployProject)

    @Query("DELETE FROM cpanel_deploy_projects WHERE id = :id")
    suspend fun deleteDeployProjectById(id: Int)

    @Query("UPDATE cpanel_deploy_projects SET status = :status, logs = :logs, lastDeployTime = :timestamp, currentCommit = :commit WHERE id = :id")
    suspend fun updateDeployStatus(id: Int, status: String, logs: String, timestamp: Long, commit: String)


    // --- SECURITY & FIREWALL ---
    @Query("SELECT * FROM cpanel_firewall_rules ORDER BY createdTime DESC")
    fun getAllFirewallRulesFlow(): Flow<List<CPanelFirewallRule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFirewallRule(rule: CPanelFirewallRule)

    @Query("DELETE FROM cpanel_firewall_rules WHERE id = :id")
    suspend fun deleteFirewallRuleById(id: Int)


    // --- USER PROFILE & ROLE MANAGEMENT ---
    @Query("SELECT * FROM cpanel_users ORDER BY username ASC")
    fun getAllUsersFlow(): Flow<List<CPanelUser>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: CPanelUser)

    @Query("DELETE FROM cpanel_users WHERE id = :id")
    suspend fun deleteUserById(id: Int)


    // --- BILLING & PAYMENT CARDS ---
    @Query("SELECT * FROM cpanel_saved_cards ORDER BY savedTime DESC")
    fun getAllSavedCardsFlow(): Flow<List<CPanelSavedCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedCard(card: CPanelSavedCard)

    @Query("DELETE FROM cpanel_saved_cards WHERE id = :id")
    suspend fun deleteSavedCardById(id: Int)


    // --- SYSTEM MONITORING CONFIG ---
    @Query("SELECT * FROM cpanel_monitoring_configs WHERE id = 1")
    fun getMonitoringConfigFlow(): Flow<CPanelMonitoringConfig?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonitoringConfig(config: CPanelMonitoringConfig)
}
