package com.aether.player

import com.aether.player.data.model.Song
import com.aether.player.data.model.SortBy
import com.aether.player.data.model.SortOrder
import org.junit.Assert.assertEquals
import org.junit.Test

class MusicRepositoryTest {

    private val sampleSongs = listOf(
        Song(id = 1, title = "Zebra", artist = "Artist B", album = "Album Y", albumId = 1, uri = "uri_1", duration = 180000, dateAdded = 1000),
        Song(id = 2, title = "Alpha", artist = "Artist A", album = "Album Z", albumId = 2, uri = "uri_2", duration = 240000, dateAdded = 2000),
        Song(id = 3, title = "Beta", artist = "Artist C", album = "Album X", albumId = 3, uri = "uri_3", duration = 120000, dateAdded = 1500)
    )

    @Test
    fun testSongSortingByTitleAscending() {
        val comparator = compareBy<Song> { it.title.lowercase() }
        val sorted = sampleSongs.sortedWith(comparator)

        assertEquals("Alpha", sorted[0].title)
        assertEquals("Beta", sorted[1].title)
        assertEquals("Zebra", sorted[2].title)
    }

    @Test
    fun testSongSortingByDurationDescending() {
        val comparator = compareBy<Song> { it.duration }.reversed()
        val sorted = sampleSongs.sortedWith(comparator)

        assertEquals(240000L, sorted[0].duration)
        assertEquals(180000L, sorted[1].duration)
        assertEquals(120000L, sorted[2].duration)
    }

    @Test
    fun testGroupingByArtist() {
        val grouped = sampleSongs.groupBy { it.artist }
        assertEquals(3, grouped.keys.size)
        assertEquals("Artist A", grouped.keys.find { it == "Artist A" })
    }

    @Test
    fun testSearchFiltering() {
        val query = "alpha"
        val filtered = sampleSongs.filter { it.title.lowercase().contains(query) || it.artist.lowercase().contains(query) }
        assertEquals(1, filtered.size)
        assertEquals("Alpha", filtered[0].title)
    }
}
