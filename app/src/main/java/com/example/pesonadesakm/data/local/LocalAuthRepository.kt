package com.example.pesonadesakm.data.local

import com.example.pesonadesakm.data.model.UserProfile
import com.example.pesonadesakm.data.repo.AuthRepository
import java.security.MessageDigest

class LocalAuthRepository : AuthRepository {

    // Menggunakan companion object agar data persisten di memori selama aplikasi hidup,
    // tidak ter-reset setiap kali LoginActivity/RegisterActivity baru dibuat.
    companion object {
        private val memoryAccounts = mutableMapOf<String, Pair<String, UserProfile>>()
        private var isInitialized = false

        private fun hashPassword(password: String): String {
            val bytes = password.toByteArray()
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(bytes)
            return digest.fold("") { str, it -> str + "%02x".format(it) }
        }
    }

    init {
        if (!isInitialized) {
            val defaultUser = UserProfile(
                username = "dakhwan",
                displayName = "Dzakhwan",
                email = "dakhwan@example.com",
                phone = "08123456789",
                avatarUrl = null
            )
            memoryAccounts["dakhwan"] = Pair(hashPassword("dakhwan"), defaultUser)
            memoryAccounts["dakhwan@example.com"] = Pair(hashPassword("dakhwan"), defaultUser)
            isInitialized = true
        }
    }

    override fun login(id: String, pw: String): Result<UserProfile> {
        return try {
            val account = memoryAccounts[id]
            if (account != null && account.first == hashPassword(pw)) {
                Result.success(account.second)
            } else {
                Result.failure(Exception("Username/Email atau Password salah"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun register(name: String, email: String, phone: String, pw: String): Result<UserProfile> {
        return try {
            if (memoryAccounts.containsKey(email)) {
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
            memoryAccounts[email] = Pair(hashedPw, newUser)
            memoryAccounts[username] = Pair(hashedPw, newUser)
            Result.success(newUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun logout() {
        // Ditangani di UI dengan clear Prefs
    }
}