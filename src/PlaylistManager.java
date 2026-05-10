import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PlaylistManager {
    private static final String MASTER_PLAYLIST_FILE = "playlists.txt";
    private static final String ALL_SONGS_PLAYLIST = "All Songs";

    public void initializeAllSongsPlaylist() throws IOException {
        List<String> playlists = getAllPlaylists();
        if (!playlists.contains(ALL_SONGS_PLAYLIST)) {
            addPlaylist(ALL_SONGS_PLAYLIST);
        }
    }

    public List<String> getAllPlaylists() {
        List<String> playlists = new ArrayList<>();
        File file = new File(MASTER_PLAYLIST_FILE);
        if (!file.exists()) return playlists;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) playlists.add(line.trim());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return playlists;
    }

    public void addPlaylist(String playlistName) throws IOException {
        List<String> playlists = getAllPlaylists();
        if (!playlists.contains(playlistName)) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(MASTER_PLAYLIST_FILE, true))) {
                bw.write(playlistName);
                bw.newLine();
            }
        }
    }

    public void createNewPlaylist(String playlistName) throws IOException {
        addPlaylist(playlistName);
        // Create empty playlist file
        String filename = getPlaylistFileName(playlistName);
        File file = new File(filename);
        if (!file.exists()) {
            file.createNewFile();
        }
    }

    public static String getPlaylistFileName(String playlistName) {
        return "playlist_" + playlistName.replaceAll("\\s+", "_") + ".txt";
    }

    public void savePlaylistSongs(String playlistName, List<String> songs) throws IOException {
        String filename = getPlaylistFileName(playlistName);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (String songPath : songs) {
                bw.write(songPath);
                bw.newLine();
            }
        }
    }

    public List<String> loadPlaylistSongs(String playlistName) throws IOException {
        List<String> songs = new ArrayList<>();
        String filename = getPlaylistFileName(playlistName);
        File file = new File(filename);
        if (!file.exists()) return songs;

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    songs.add(line.trim());
                }
            }
        }
        return songs;
    }

    public void addSongToPlaylist(String playlistName, String songPath) throws IOException {
        List<String> songs = loadPlaylistSongs(playlistName);
        if (!songs.contains(songPath)) {
            songs.add(songPath);
            savePlaylistSongs(playlistName, songs);
        }
    }

    public void removeSongFromPlaylist(String playlistName, String songPath) throws IOException {
        List<String> songs = loadPlaylistSongs(playlistName);
        songs.remove(songPath);
        savePlaylistSongs(playlistName, songs);
    }
}
