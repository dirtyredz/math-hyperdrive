package com.dirtyredz.astromath.settings

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import java.io.File

data class PackageIdentity(val packageName: String, val versionCode: Long, val signers: Set<String>)

class PackageInspector(
    private val packageManager: PackageManager,
    private val installedPackage: String
) {
    // Android 9 and 10 read an archive's certificates only when GET_SIGNATURES is also set.
    @Suppress("DEPRECATION")
    private val flags = PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_SIGNATURES

    fun installed(): PackageIdentity = identity(
        packageManager.getPackageInfo(installedPackage, flags)
    )

    fun archive(file: File): PackageIdentity = identity(
        packageManager.getPackageArchiveInfo(file.path, flags) ?: error("Invalid APK")
    )

    private fun identity(info: PackageInfo) = PackageIdentity(
        info.packageName,
        info.longVersionCode,
        info.signingInfo?.apkContentsSigners.orEmpty().map { sha256(it.toByteArray()) }.toSet()
    )
}
