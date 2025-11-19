package com.example.koogimagegallery

import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.reflect.ToolSet

import android.content.Context
import android.provider.MediaStore
import android.util.Log

@LLMDescription("Tools for accessing and searching the device photo gallery")
class GalleryTools(private val context: Context) : ToolSet {

    @Tool
    @LLMDescription("Returns the total number of photos currently in the user's gallery.")
    fun getPhotoCount(): Int {
        var count = 0

        // Define the URI for querying images
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        // Query the ContentResolver
        try {
            // contentResolver.query requires a ContentResolver instance
            context.contentResolver.query(
                uri,
                arrayOf(MediaStore.MediaColumns._ID), // Just need the ID column to count rows
                null,
                null,
                null
            )?.use { cursor ->
                // The cursor automatically holds the count of matching items (photos)
                count = cursor.count
                Log.d("GalleryTools", "Found $count photos via MediaStore.")
            }
        } catch (e: SecurityException) {
            // This happens if permission is not granted (the next step!)
            Log.e("GalleryTools", "Security error: Permission denied to read media.", e)
            // Return 0 so the agent doesn't crash but reports no photos found
            return 0
        } catch (e: Exception) {
            Log.e("GalleryTools", "Error querying media store.", e)
            return 0
        }

        return count
    }

    @Tool
    @LLMDescription("Searches the gallery for the N most recent photo file paths and returns them as a list of strings.")
    fun getRecentPhotos(
        @LLMDescription("The number of recent photos to retrieve (e.g., 5 or 10).")
        count: Int
    ): List<String> {
        // Mock for now, just to prove the agent calls it
        Log.i("GalleryTools", "Agent requested $count recent photos.")
        return listOf(
            "/storage/emulated/0/DCIM/Camera/IMG_20251118_001.jpg",
            "/storage/emulated/0/DCIM/Camera/IMG_20251118_002.jpg"
        )
    }
}