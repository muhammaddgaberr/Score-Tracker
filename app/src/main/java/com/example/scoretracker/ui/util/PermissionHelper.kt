package com.example.scoretracker.ui.util

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment

class PermissionHelper(
    fragment: Fragment,
    private val onResult: (granted: Boolean) -> Unit
) {
    private val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        Manifest.permission.READ_MEDIA_IMAGES
    else
        Manifest.permission.READ_EXTERNAL_STORAGE

    private val launcher: ActivityResultLauncher<String> =
        fragment.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            onResult(granted)
        }

    private val context get() = launcher.let {
        // We use the fragment's context indirectly via the result contract
        null
    }

    fun requestIfNeeded(fragment: Fragment) {
        val ctx = fragment.requireContext()
        if (ContextCompat.checkSelfPermission(ctx, permission) == PackageManager.PERMISSION_GRANTED) {
            onResult(true)
        } else {
            launcher.launch(permission)
        }
    }
}
