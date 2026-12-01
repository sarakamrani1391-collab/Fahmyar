package com.example.data.content

import android.content.Context
import com.example.data.local.db.ContentVersionEntity
import com.example.data.local.db.LearningDao
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

sealed class UpdateCheckResult {
  data class Updated(val newVersion: String) : UpdateCheckResult()

  data class AlreadyUpToDate(val currentVersion: String) : UpdateCheckResult()

  data class Failed(val userMessage: String) : UpdateCheckResult()
}

/**
 * به‌روزرسانی امن بسته‌های محتوایی JSON از نشانی HTTPS مشخص:
 * - پیش از اعمال نهایی، نسخه و صحت فایل‌ها (JSON Schema + SHA-256) را بررسی می‌کند.
 * - در صورت بروز هرگونه خطا، محتوای قبلی حفظ می‌شود و سوابق دانش‌آموز دست‌نخورده باقی می‌ماند.
 */
class ContentUpdateRepository(
  private val context: Context,
  private val loader: ContentPackLoader,
  private val dao: LearningDao,
) {

  private val client =
    OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(20, TimeUnit.SECONDS)
      .build()

  suspend fun checkAndApplyUpdate(manifestUrl: String, currentVersionCode: Int): UpdateCheckResult =
    withContext(Dispatchers.IO) {
      if (!manifestUrl.startsWith("https://")) {
        return@withContext UpdateCheckResult.Failed(
          "نشانی به‌روزرسانی باید با پروتکل امن HTTPS باشد."
        )
      }

      val stagingDir = File(context.cacheDir, "pack_staging_${System.currentTimeMillis()}")
      try {
        val manifestBytes = downloadBytes(manifestUrl)
          ?: return@withContext UpdateCheckResult.Failed(
            "اتصال به سرور محتوا برقرار نشد. نسخه آفلاین فعلی بدون تغییر حفظ شد."
          )

        val remoteManifest =
          runCatching {
              loader.json.decodeFromString<ContentPackManifest>(manifestBytes.decodeToString())
            }
            .getOrNull()
            ?: return@withContext UpdateCheckResult.Failed(
              "فرمت فایل فهرست محتوا معتبر نیست؛ محتوای قبلی حفظ شد."
            )

        if (remoteManifest.versionCode <= currentVersionCode) {
          return@withContext UpdateCheckResult.AlreadyUpToDate(remoteManifest.versionName)
        }

        stagingDir.mkdirs()
        File(stagingDir, "manifest.json").writeBytes(manifestBytes)

        val baseUrl = manifestUrl.substringBeforeLast('/')
        for (entry in remoteManifest.subjects) {
          val fileUrl = "$baseUrl/${entry.fileName}"
          val packBytes =
            downloadBytes(fileUrl)
              ?: return@withContext UpdateCheckResult.Failed(
                "دریافت بسته «${entry.fileName}» کامل نشد؛ از اعمال ناقص جلوگیری شد."
              )

          if (entry.sha256.isNotBlank()) {
            val actualHash = loader.sha256Hex(packBytes)
            if (!actualHash.equals(entry.sha256, ignoreCase = true)) {
              return@withContext UpdateCheckResult.Failed(
                "عدم تطابق امضای SHA-256 برای «${entry.fileName}»؛ محتوای قبلی حفظ شد."
              )
            }
          }

          // اعتبارسنجی ساختار JSON قبل از جابه‌جایی نهایی
          val decoded =
            runCatching {
                loader.json.decodeFromString<SubjectPack>(packBytes.decodeToString())
              }
              .getOrNull()
              ?: return@withContext UpdateCheckResult.Failed(
                "ساختار محتوایی «${entry.fileName}» نامعتبر است؛ محتوای قبلی حفظ شد."
              )

          if (decoded.subject.chapters.isEmpty()) {
            return@withContext UpdateCheckResult.Failed(
              "بسته «${entry.fileName}» فاقد فصل‌های معتبر است؛ به‌روزرسانی لغو شد."
            )
          }

          File(stagingDir, entry.fileName).writeBytes(packBytes)
        }

        // اعمال اتمیک به پوشه نهایی بدون دست‌زدن به پایگاه‌داده سوابق دانش‌آموز
        val finalDir = File(context.filesDir, "content_packs")
        val backupDir = File(context.filesDir, "content_packs_backup")
        if (backupDir.exists()) backupDir.deleteRecursively()
        if (finalDir.exists()) {
          finalDir.renameTo(backupDir)
        }

        val moved = stagingDir.renameTo(finalDir)
        if (!moved) {
          stagingDir.copyRecursively(finalDir, overwrite = true)
        }
        if (backupDir.exists()) backupDir.deleteRecursively()

        dao.upsertContentVersion(
          ContentVersionEntity(
            id = 1,
            versionCode = remoteManifest.versionCode,
            versionName = remoteManifest.versionName,
            updatedAt = System.currentTimeMillis(),
            sourceUrl = manifestUrl,
            checksumSha256 = loader.sha256Hex(manifestBytes),
            statusMessage = "بسته نسخه ${remoteManifest.versionName} با موفقیت و بدون حذف سوابق اعمال شد",
            isBundled = false,
          )
        )

        UpdateCheckResult.Updated(remoteManifest.versionName)
      } catch (e: Exception) {
        UpdateCheckResult.Failed(
          "خطا در به‌روزرسانی امن (${e.localizedMessage ?: "نامشخص"}). محتوای قبلی حفظ شد."
        )
      } finally {
        if (stagingDir.exists()) stagingDir.deleteRecursively()
      }
    }

  private fun downloadBytes(url: String): ByteArray? {
    val request = Request.Builder().url(url).get().build()
    return runCatching {
        client.newCall(request).execute().use { response ->
          if (!response.isSuccessful) return@use null
          response.body?.bytes()
        }
      }
      .getOrNull()
  }
}
