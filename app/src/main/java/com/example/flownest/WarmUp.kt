package com.flownest.app.ui

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel

/**
 * صرف composition میں Inject کرنے کے لیے:
 * SeedViewModel کی init بلاک چل جائے گا اور ایک بار سیڈنگ ہو جائے گی۔
 */
@Composable
fun AppWarmUp() {
    // صرف obtain کرنا کافی ہے — init {} خود ہی چلتا ہے
    hiltViewModel<SeedViewModel>()
}
