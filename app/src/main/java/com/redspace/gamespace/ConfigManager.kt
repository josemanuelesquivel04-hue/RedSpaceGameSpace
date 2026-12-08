package com.redspace.gamespace

import android.content.Context

object ConfigManager {
    private const val PREFS = "redspace_prefs"

    fun getApiKey(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("api_key", "") ?: ""

    fun setApiKey(ctx: Context, value: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("api_key", value.trim()).apply()
    }

    fun getModelName(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("model_name", "gemini-2.5-flash") ?: "gemini-2.5-flash"

    fun setModelName(ctx: Context, value: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("model_name", value.trim()).apply()
    }

    fun getCrosshairSize(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("ch_size", 36)

    fun setCrosshairSize(ctx: Context, px: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("ch_size", px).apply()
    }

    fun getCrosshairColor(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("ch_color", 0xFF00FF88.toInt())

    fun setCrosshairColor(ctx: Context, color: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("ch_color", color).apply()
    }

    fun isCrosshairEnabled(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("ch_enabled", true)

    fun setCrosshairEnabled(ctx: Context, enabled: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("ch_enabled", enabled).apply()
    }

    fun getEdgeWidth(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("edge_width", 35)

    fun setEdgeWidth(ctx: Context, px: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("edge_width", px).apply()
    }

    fun isEdgeGuardEnabled(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("edge_enabled", true)

    fun setEdgeGuardEnabled(ctx: Context, enabled: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("edge_enabled", enabled).apply()
    }

    fun isJoyRingEnabled(ctx: Context): Boolean =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("joy_enabled", true)

    fun setJoyRingEnabled(ctx: Context, enabled: Boolean) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("joy_enabled", enabled).apply()
    }

    fun getJoySize(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("joy_size", 180)

    fun setJoySize(ctx: Context, px: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("joy_size", px).apply()
    }

    fun getJoyX(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("joy_x", 110)

    fun getJoyY(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("joy_y", 520)

    fun setJoyPos(ctx: Context, x: Int, y: Int) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putInt("joy_x", x)
            .putInt("joy_y", y)
            .apply()
    }
}
