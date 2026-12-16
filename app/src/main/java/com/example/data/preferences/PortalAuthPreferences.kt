package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.portalAuthDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "portal_auth_settings"
)

enum class PortalRole(
    val titleEn: String,
    val titleBn: String
) {
    HEADMASTER("Headmaster", "প্রধান শিক্ষক"),
    TEACHER("Teacher", "শিক্ষক"),
    STUDENT("Student", "শিক্ষার্থী"),
    GUARDIAN("Guardian", "অভিভাবক")
}

data class PortalUserSession(
    val isLoggedIn: Boolean = false,
    val fullName: String = "",
    val emailOrId: String = "",
    val role: PortalRole = PortalRole.STUDENT,
    val phone: String = ""
)

data class HelpSettings(
    val showBilingualHints: Boolean = true,
    val showTarekAssistantCard: Boolean = true,
    val showHotlineQuickAccess: Boolean = true
)

sealed interface AuthActionResult {
    data class Success(val session: PortalUserSession) : AuthActionResult
    data class Error(val message: String) : AuthActionResult
}

class PortalAuthRepository(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val FULL_NAME = stringPreferencesKey("full_name")
        val EMAIL_OR_ID = stringPreferencesKey("email_or_id")
        val ROLE = stringPreferencesKey("role")
        val PHONE = stringPreferencesKey("phone")
        // Stored registered credential hashes serialized as "id|hash|name|role|phone;;..."
        val REGISTERED_ACCOUNTS = stringPreferencesKey("registered_accounts")

        // Help Settings
        val HELP_BILINGUAL = booleanPreferencesKey("help_bilingual")
        val HELP_TAREK_CARD = booleanPreferencesKey("help_tarek_card")
        val HELP_HOTLINE_QUICK = booleanPreferencesKey("help_hotline_quick")
    }

    val sessionFlow: Flow<PortalUserSession> = context.portalAuthDataStore.data.map { prefs ->
        PortalUserSession(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            fullName = prefs[Keys.FULL_NAME].orEmpty(),
            emailOrId = prefs[Keys.EMAIL_OR_ID].orEmpty(),
            role = prefs[Keys.ROLE]
                ?.let { runCatching { PortalRole.valueOf(it) }.getOrNull() }
                ?: PortalRole.STUDENT,
            phone = prefs[Keys.PHONE].orEmpty()
        )
    }

    val helpSettingsFlow: Flow<HelpSettings> = context.portalAuthDataStore.data.map { prefs ->
        HelpSettings(
            showBilingualHints = prefs[Keys.HELP_BILINGUAL] ?: true,
            showTarekAssistantCard = prefs[Keys.HELP_TAREK_CARD] ?: true,
            showHotlineQuickAccess = prefs[Keys.HELP_HOTLINE_QUICK] ?: true
        )
    }

    suspend fun registerAccount(
        fullName: String,
        emailOrId: String,
        password: String,
        role: PortalRole,
        phone: String
    ): AuthActionResult {
        val cleanName = fullName.trim()
        val cleanId = emailOrId.trim().lowercase()
        val cleanPhone = phone.trim()

        if (cleanName.isBlank()) {
            return AuthActionResult.Error("Please enter your full name.")
        }
        if (cleanId.isBlank()) {
            return AuthActionResult.Error("Please enter an email, phone, or student ID.")
        }
        if (password.length < 4) {
            return AuthActionResult.Error("Password/PIN must be at least 4 characters.")
        }

        val passwordHash = sha256(password)
        val currentPrefs = context.portalAuthDataStore.data.first()
        val accounts = parseAccounts(currentPrefs[Keys.REGISTERED_ACCOUNTS].orEmpty()).toMutableMap()

        accounts[cleanId] = StoredAccount(
            id = cleanId,
            passwordHash = passwordHash,
            fullName = cleanName,
            role = role,
            phone = cleanPhone
        )

        val session = PortalUserSession(
            isLoggedIn = true,
            fullName = cleanName,
            emailOrId = cleanId,
            role = role,
            phone = cleanPhone
        )

        context.portalAuthDataStore.edit { prefs ->
            prefs[Keys.REGISTERED_ACCOUNTS] = serializeAccounts(accounts)
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.FULL_NAME] = session.fullName
            prefs[Keys.EMAIL_OR_ID] = session.emailOrId
            prefs[Keys.ROLE] = session.role.name
            prefs[Keys.PHONE] = session.phone
        }

        return AuthActionResult.Success(session)
    }

    suspend fun signIn(
        emailOrId: String,
        password: String,
        role: PortalRole
    ): AuthActionResult {
        val cleanId = emailOrId.trim().lowercase()
        if (cleanId.isBlank()) {
            return AuthActionResult.Error("Please enter your Email, Student ID, or Phone.")
        }
        if (password.length < 4) {
            return AuthActionResult.Error("Password/PIN must be at least 4 characters.")
        }

        val currentPrefs = context.portalAuthDataStore.data.first()
        val accounts = parseAccounts(currentPrefs[Keys.REGISTERED_ACCOUNTS].orEmpty())
        val existing = accounts[cleanId]

        if (existing != null) {
            if (existing.passwordHash != sha256(password)) {
                return AuthActionResult.Error("Incorrect password/PIN for $cleanId.")
            }
            val session = PortalUserSession(
                isLoggedIn = true,
                fullName = existing.fullName,
                emailOrId = existing.id,
                role = existing.role,
                phone = existing.phone
            )
            persistSession(session)
            return AuthActionResult.Success(session)
        }

        // Built-in verified school staff quick sign-in OR seamless first-time school sign-in
        val builtIn = builtInSchoolAccount(cleanId, password, role)
        if (builtIn != null) {
            persistSession(builtIn)
            return AuthActionResult.Success(builtIn)
        }

        // Register & sign in directly if new user uses Sign In cleanly
        val derivedName = cleanId.substringBefore("@")
            .replace(".", " ")
            .replace("_", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { it.uppercase() }
            }
            .ifBlank { "${role.titleEn} User" }

        return registerAccount(
            fullName = derivedName,
            emailOrId = cleanId,
            password = password,
            role = role,
            phone = if (cleanId.all { it.isDigit() || it == '+' }) cleanId else ""
        )
    }

    suspend fun signOut() {
        context.portalAuthDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.FULL_NAME] = ""
            prefs[Keys.EMAIL_OR_ID] = ""
            prefs[Keys.PHONE] = ""
        }
    }

    suspend fun updateHelpSettings(
        showBilingualHints: Boolean? = null,
        showTarekAssistantCard: Boolean? = null,
        showHotlineQuickAccess: Boolean? = null
    ) {
        context.portalAuthDataStore.edit { prefs ->
            showBilingualHints?.let { prefs[Keys.HELP_BILINGUAL] = it }
            showTarekAssistantCard?.let { prefs[Keys.HELP_TAREK_CARD] = it }
            showHotlineQuickAccess?.let { prefs[Keys.HELP_HOTLINE_QUICK] = it }
        }
    }

    private suspend fun persistSession(session: PortalUserSession) {
        context.portalAuthDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = session.isLoggedIn
            prefs[Keys.FULL_NAME] = session.fullName
            prefs[Keys.EMAIL_OR_ID] = session.emailOrId
            prefs[Keys.ROLE] = session.role.name
            prefs[Keys.PHONE] = session.phone
        }
    }

    private fun builtInSchoolAccount(
        id: String,
        password: String,
        requestedRole: PortalRole
    ): PortalUserSession? {
        return when {
            id == "admin@assimschool.edu.bd" && password == "2027" -> PortalUserSession(
                isLoggedIn = true,
                fullName = "Md. Abdur Rezzak (Headmaster)",
                emailOrId = id,
                role = PortalRole.HEADMASTER,
                phone = "01731038694"
            )
            id == "teacher@assimschool.edu.bd" && password == "2027" -> PortalUserSession(
                isLoggedIn = true,
                fullName = "Janab Amir Hossain",
                emailOrId = id,
                role = PortalRole.TEACHER,
                phone = "01731038694"
            )
            id == "student@assimschool.edu.bd" && password == "2027" -> PortalUserSession(
                isLoggedIn = true,
                fullName = "Assim Student Portal",
                emailOrId = id,
                role = requestedRole,
                phone = ""
            )
            else -> null
        }
    }

    private data class StoredAccount(
        val id: String,
        val passwordHash: String,
        val fullName: String,
        val role: PortalRole,
        val phone: String
    )

    private fun parseAccounts(raw: String): Map<String, StoredAccount> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";;")
            .mapNotNull { entry ->
                val parts = entry.split("|")
                if (parts.size < 5) null
                else {
                    val role = runCatching { PortalRole.valueOf(parts[3]) }.getOrDefault(PortalRole.STUDENT)
                    StoredAccount(parts[0], parts[1], parts[2], role, parts[4])
                }
            }
            .associateBy { it.id }
    }

    private fun serializeAccounts(accounts: Map<String, StoredAccount>): String {
        return accounts.values.joinToString(";;") { acc ->
            val safeName = acc.fullName.replace("|", " ").replace(";", " ")
            val safePhone = acc.phone.replace("|", " ").replace(";", " ")
            "${acc.id}|${acc.passwordHash}|$safeName|${acc.role.name}|$safePhone"
        }
    }

    companion object {
        fun sha256(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
