package com.example.pesonadesakm.util

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_pref", Context.MODE_PRIVATE)
    
    var isLogin: Boolean
        get() = prefs.getBoolean("isLogin", false)
        set(value) = prefs.edit().putBoolean("isLogin", value).apply()

    var username: String?
        get() = prefs.getString("username", null)
        set(value) = prefs.edit().putString("username", value).apply()
        
    var displayName: String?
        get() = prefs.getString("display_name", null)
        set(value) = prefs.edit().putString("display_name", value).apply()
        
    var email: String?
        get() = prefs.getString("email", null)
        set(value) = prefs.edit().putString("email", value).apply()

    var phone: String?
        get() = prefs.getString("phone", null)
        set(value) = prefs.edit().putString("phone", value).apply()
        
    var avatarUrl: String?
        get() = prefs.getString("avatar_url", null)
        set(value) = prefs.edit().putString("avatar_url", value).apply()
        
    var rememberMe: Boolean
        get() = prefs.getBoolean("remember_me", false)
        set(value) = prefs.edit().putBoolean("remember_me", value).apply()

    var tutorialSeen: Boolean
        get() = prefs.getBoolean("tutorial_seen", false)
        set(value) = prefs.edit().putBoolean("tutorial_seen", value).apply()

    var lang: String
        get() = prefs.getString("lang", "id") ?: "id"
        set(value) = prefs.edit().putString("lang", value).apply()

    fun clear() {
        val tutorial = tutorialSeen
        prefs.edit().clear().apply()
        tutorialSeen = tutorial
    }
}