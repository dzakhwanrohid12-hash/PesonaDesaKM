package com.example.pesonadesakm.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.pesonadesakm.data.model.UserProfile
import com.example.pesonadesakm.data.repo.AuthRepository
import java.security.MessageDigest

/**
 * Akun hasil Register disimpan di file SharedPreferences terpisah "auth_local"
 * (bukan "user_pref"), agar tidak ikut terhapus saat logout dan tetap ada
 * setelah aplikasi ditutup total. Password hanya disimpan sebagai hash SHA-256.
 */
class LocalAuthRepository(context: Context) : AuthRepository {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        if (!prefs.contains(DEFAULT_USERNAME)) {
            val defaultUser = UserProfile(
                username = DEFAULT_USERNAME,
                displayName = "Dzakhwan",
                email = DEFAULT_EMAIL,
                phone = "08123456789",
                avatarUrl = null
            )
            saveAccount(DEFAULT_USERNAME, hashPassword(DEFAULT_USERNAME), defaultUser)
        }
    }

    override fun login(id: String, pw: String): Result<UserProfile> {
        return try {
            val account = readAccount(id)
            if (account != null && account.first == hashPassword(pw)) {
                Result.success(account.second)
            } else {
                Result.failure(Exception("Username/Email atau Password salah"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun register(name: String, email: String, phone: String, pw: String):
            Result<UserProfile> {
        return try {
            if (prefs.contains(email)) {
                return Result.failure(Exception("Email sudah terdaftar"))
            }
            val username = email.substringBefore("@")
            val newUser = UserProfile(
                username = username,
                displayName = name,
                email = email,
                phone = phone,
                avatarUrl = null
            )
            val hashedPw = hashPassword(pw)
            saveAccount(username, hashedPw, newUser)
            Result.success(newUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun logout() {
        // Ditangani di UI dengan clear Prefs ("user_pref")
    }

    fun changePassword(id: String, oldPw: String, newPw: String): Result<Unit> {
        return try {
            val account = readAccount(id) ?: return Result.failure(Exception("Akun tidak ditemukan"))
            if (account.first != hashPassword(oldPw)) {
                return Result.failure(Exception("Password lama salah"))
            }
            saveAccount(account.second.username, hashPassword(newPw), account.second)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun saveAccount(username: String, hashedPw: String, user: UserProfile) {
        val payload = encode(hashedPw, user)
        prefs.edit()
            .putString(user.username, payload)
            .putString(user.email, payload)
            .apply()
    }

    private fun readAccount(id: String): Pair<String, UserProfile>? {
        val raw = prefs.getString(id, null) ?: return null
        return decode(raw)
    }

    private fun encode(hashedPw: String, user: UserProfile): String {
        return listOf(
            hashedPw,
            user.username,
            user.displayName,
            user.email,
            user.phone,
            user.avatarUrl ?: ""
        ).joinToString(SEPARATOR)
    }

    private fun decode(raw: String): Pair<String, UserProfile>? {
        val parts = raw.split(SEPARATOR)
        if (parts.size < 6) return null
        val hashedPw = parts[0]
        val user = UserProfile(
            username = parts[1],
            displayName = parts[2],
            email = parts[3],
            phone = parts[4],
            avatarUrl = parts[5].ifEmpty { null }
        )
        return Pair(hashedPw, user)
    }

    private fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, byte -> str + "%02x".format(byte) }
    }

    companion object {
        private const val PREFS_NAME = "auth_local"
        private const val SEPARATOR = "\u0001"
        private const val DEFAULT_USERNAME = "dakhwan"
        private const val DEFAULT_EMAIL = "dakhwan@example.com"
    }
}
