package com.g58810.project_1.model.download

/**
 * A simple interface for downloading files.
 */
interface Downloader {

    /**
     * Downloads a file from the given URL and saves it with the specified lesson name.
     *
     * @param url The URL of the file to download.
     * @param lesson The name of the lesson (used for naming the file or other related purposes).
     * @return The ID of the download, which can be used to query the status of the download.
     */
    fun downloadFile(url: String, lesson: String): Long
}