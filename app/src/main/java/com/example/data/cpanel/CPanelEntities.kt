package com.example.data.cpanel

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cpanel_files")
data class CPanelFile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val path: String, // e.g., "/" or "/public_html" or "/public_html/css"
    val content: String = "",
    val permissions: String = "0644",
    val isFolder: Boolean = false,
    val sizeKb: Int = 4,
    val modifiedTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "cpanel_websites")
data class CPanelWebSite(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val domain: String,
    val title: String,
    val template: String, // "Blog", "E-Commerce", "Portfolio"
    val heroText: String,
    val bodyText: String = "Selamat datang ke laman web saya yang dibina menggunakan cPanel Website Builder.",
    val accentColor: String = "#FF1493", // Hex color
    val isPublished: Boolean = false,
    val layoutJson: String = "" // Custom components or style JSON
)

@Entity(tableName = "cpanel_databases")
data class CPanelSqlDatabase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val type: String, // "MySQL" or "PostgreSQL"
    val assignedUser: String? = null,
    val sizeMb: Double = 0.0,
    val createdTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "cpanel_db_users")
data class CPanelDbUser(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val privileges: String = "ALL PRIVILEGES",
    val createdTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "cpanel_emails")
data class CPanelEmail(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String, // e.g., "admin@myblog.com"
    val forwardTo: String? = null,
    val autoResponse: String? = null,
    val spamFilterEnabled: Boolean = true,
    val quotaMb: Int = 500,
    val usageMb: Double = 0.0
)

@Entity(tableName = "cpanel_mail_messages")
data class CPanelMailMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val recipientEmail: String,
    val sender: String,
    val subject: String,
    val body: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "cpanel_dns_records")
data class CPanelDnsRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val domain: String,
    val name: String, // e.g., "@", "www", "mail"
    val type: String, // "A", "CNAME", "MX", "TXT"
    val value: String,
    val ttl: Int = 14400
)

@Entity(tableName = "cpanel_domains")
data class CPanelDomain(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val isSubdomain: Boolean = false,
    val documentRoot: String = "/public_html",
    val sslEnabled: Boolean = false,
    val sslExpiry: Long? = null
)

@Entity(tableName = "cpanel_deploy_projects")
data class CPanelDeployProject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val gitRepo: String,
    val branch: String = "main",
    val targetDomain: String,
    val status: String = "Idle", // Idle, Deploying, Success, Failed
    val logs: String = "",
    val lastDeployTime: Long? = null,
    val currentCommit: String = "N/A"
)

@Entity(tableName = "cpanel_firewall_rules")
data class CPanelFirewallRule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ipAddress: String,
    val action: String = "BLOCK", // ALLOW, BLOCK
    val description: String = "",
    val createdTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "cpanel_users")
data class CPanelUser(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val role: String, // "Admin", "Webmaster", "Database Manager", "Guest"
    val privilegesJson: String, // e.g. "read_files,edit_files,manage_db,create_dns,manage_ssl,git_deploy"
    val createdTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "cpanel_saved_cards")
data class CPanelSavedCard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cardholderName: String,
    val cardNumber: String,
    val expiryDate: String, // MM/YY
    val cvc: String,
    val cardType: String, // "Visa", "Mastercard", "AMEX"
    val savedTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "cpanel_monitoring_configs")
data class CPanelMonitoringConfig(
    @PrimaryKey val id: Int = 1,
    val cpuThreshold: Int = 80,
    val ramThreshold: Int = 85,
    val notificationEmail: String = "admin@utama.com",
    val channelWebmail: Boolean = true,
    val channelTelegram: Boolean = false,
    val channelSms: Boolean = false,
    val nginxAlert: Boolean = true,
    val mysqlAlert: Boolean = true
)

