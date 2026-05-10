import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;
import java.awt.Desktop;
import java.nio.file.*;

public class MusicPlayerLogic {
    // DSA Concepts Implementation
    private Stack<String> recentlyPlayedStack;  // Stack for recently played songs
    private Queue<Process> mediaProcessQueue;   // Queue to manage media processes
    private String currentlyPlayingSong;        // Track current song
    private Process currentMediaProcess;        // Track current process
    
    private static final String SONGS_DIR = "songs/";
    private static final String PLAYLIST_FILE = "playlist.txt";
    private static final String RECENTLY_PLAYED_FILE = "recently_played.txt";
    private static final int MAX_RECENT_SONGS = 10;

    public MusicPlayerLogic() {
        new File(SONGS_DIR).mkdirs();
        recentlyPlayedStack = new Stack<>();
        mediaProcessQueue = new LinkedList<>();
        currentlyPlayingSong = null;
        currentMediaProcess = null;
        loadRecentlyPlayed();
    }

    public Node createPlaylist(String playlistName) {
        return new Node(playlistName);
    }

    public void loadSongsFromList(Node playlist, List<String> songPaths) {
        // Clear existing nodes except the head
        playlist.next = null;

        Node current = playlist;
        for (String path : songPaths) {
            Node newNode = new Node(path);
            current.next = newNode;
            newNode.prev = current;
            current = newNode;
        }
    }

    // Get current playlist songs as list of paths
    public List<String> getSongsList(Node playlist) {
        List<String> songs = new ArrayList<>();
        Node current = playlist.next;
        while (current != null) {
            songs.add(current.songPath);
            current = current.next;
        }
        return songs;
    }

    public void addSong(Node playlist, File songFile) throws IOException {
        Path source = songFile.toPath();
        Path target = Paths.get(SONGS_DIR + songFile.getName());
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);

        Node newNode = new Node(target.toString());
        Node current = playlist;
        while (current.next != null) current = current.next;
        current.next = newNode;
        newNode.prev = current;

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PLAYLIST_FILE, true))) {
            writer.write(target.toString());
            writer.newLine();
        }

        // Add to All Songs playlist
        PlaylistManager playlistManager = new PlaylistManager();
        playlistManager.addSongToPlaylist("All Songs", target.toString());

        // Add to recently played stack
        pushToRecentlyPlayed(target.toString());
    }

    public void addSongToAllSongs(File songFile) throws IOException {
        // Copy the song file to the songs directory
        Path source = songFile.toPath();
        Path target = Paths.get(SONGS_DIR + songFile.getName());
        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);

        // Add to All Songs playlist using PlaylistManager
        PlaylistManager playlistManager = new PlaylistManager();
        playlistManager.addSongToPlaylist("All Songs", target.toString());

        // Add to recently played stack
        pushToRecentlyPlayed(target.toString());
    }

    public void addPlaylist(Node playlist) throws IOException {
        File file = new File(PLAYLIST_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                addNodeFile(playlist, line);
            }
        }
    }

    private void addNodeFile(Node first, String songPath) {
        while (first.next != null) first = first.next;
        Node newNode = new Node(songPath);
        newNode.prev = first;
        first.next = newNode;
    }

    public void deleteFile(String songPath) throws IOException {
        File inputFile = new File(PLAYLIST_FILE);
        File tempFile = new File("temp.txt");
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile));
             BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!songPath.equals(line)) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        }
        if (!inputFile.delete()) throw new IOException("Failed to delete playlist file");
        if (!tempFile.renameTo(inputFile)) throw new IOException("Failed to rename temp file");

        // Remove from recently played stack
        removeFromRecentlyPlayed(songPath);
        saveRecentlyPlayed();
    }

    public Node delPos(Node playlist, int pos) throws IOException {
        if (pos < 1) return playlist;
        Node current = playlist.next; // first song node
        int count = 1;
        while (current != null && count < pos) {
            current = current.next;
            count++;
        }
        if (current == null) return playlist;

        if (current.prev != null) current.prev.next = current.next;
        if (current.next != null) current.next.prev = current.prev;

        deleteFile(current.songPath);
        return playlist;
    }

    public boolean search(Node playlist, String songName) {
        Node current = playlist.next;
        while (current != null) {
            if (current.songPath.toLowerCase().contains(songName.toLowerCase())) return true;
            current = current.next;
        }
        return false;
    }

    public String printList(Node playlist) {
        StringBuilder sb = new StringBuilder();
        Node current = playlist.next;
        while (current != null) {
            sb.append(new File(current.songPath).getName()).append("\n");
            current = current.next;
        }
        return sb.toString();
    }

    public int countNodes(Node playlist) {
        int count = 0;
        Node current = playlist.next;
        while (current != null) {
            count++;
            current = current.next;
        }
        return count;
    }

    // DSA Stack implementation for recently played
    public void pushToRecentlyPlayed(String songPath) {
        // Remove if already exists to avoid duplicates
        removeFromRecentlyPlayed(songPath);
        
        // Push to stack (most recent at top)
        recentlyPlayedStack.push(songPath);
        
        // Maintain stack size limit
        if (recentlyPlayedStack.size() > MAX_RECENT_SONGS) {
            // Convert to list, remove oldest, convert back to stack
            List<String> tempList = new ArrayList<>(recentlyPlayedStack);
            recentlyPlayedStack.clear();
            for (int i = tempList.size() - MAX_RECENT_SONGS; i < tempList.size(); i++) {
                recentlyPlayedStack.push(tempList.get(i));
            }
        }
        
        saveRecentlyPlayed();
    }

    private void removeFromRecentlyPlayed(String songPath) {
        Stack<String> tempStack = new Stack<>();
        while (!recentlyPlayedStack.isEmpty()) {
            String song = recentlyPlayedStack.pop();
            if (!song.equals(songPath)) {
                tempStack.push(song);
            }
        }
        while (!tempStack.isEmpty()) {
            recentlyPlayedStack.push(tempStack.pop());
        }
    }

    public String displayRecent() {
        StringBuilder sb = new StringBuilder();
        if (recentlyPlayedStack.isEmpty()) return "No recently played tracks.";
        
        sb.append("Recently Played Tracks:\n");
        Stack<String> tempStack = new Stack<>();
        
        // Display stack contents (most recent first)
        while (!recentlyPlayedStack.isEmpty()) {
            String song = recentlyPlayedStack.pop();
            sb.append(new File(song).getName()).append("\n");
            tempStack.push(song);
        }
        
        // Restore original stack
        while (!tempStack.isEmpty()) {
            recentlyPlayedStack.push(tempStack.pop());
        }
        
        return sb.toString();
    }

    public String lastPlayed() {
        if (recentlyPlayedStack.isEmpty()) return "No last played track.";
        return "Last Played Song: " + new File(recentlyPlayedStack.peek()).getName();
    }

    public String play(Node playlist, String songName) {
        Node current = playlist.next;
        while (current != null) {
            if (new File(current.songPath).getName().equalsIgnoreCase(songName)) {
                try {
                    playSong(current.songPath);
                    pushToRecentlyPlayed(current.songPath);
                } catch (IOException e) {
                    return "Error playing song: " + e.getMessage();
                }
                return "Now Playing: " + songName;
            }
            current = current.next;
        }
        return "Song Not Found";
    }

    public void sort(Node playlist) {
        if (playlist == null || playlist.next == null) return;
        boolean swapped;
        do {
            swapped = false;
            Node current = playlist.next;
            while (current != null && current.next != null) {
                String currName = new File(current.songPath).getName();
                String nextName = new File(current.next.songPath).getName();
                if (currName.compareToIgnoreCase(nextName) > 0) {
                    String temp = current.songPath;
                    current.songPath = current.next.songPath;
                    current.next.songPath = temp;
                    swapped = true;
                }
                current = current.next;
            }
        } while (swapped);
    }

    public void playSong(String songPath) throws IOException {
        try {
            // Stop only the current media process (not all media players)
            stopCurrentSong();
            
            File songFile = new File(songPath);
            if (!songFile.exists()) {
                throw new IOException("Song file not found: " + songPath);
            }

            // Set current song
            currentlyPlayingSong = songPath;
            
            // Try Desktop API first
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.OPEN)) {
                    desktop.open(songFile);
                    System.out.println("Playing with Desktop API: " + songFile.getName());
                    return;
                }
            }
            
            // Fallback to system commands
            playWithSystemCommand(songPath);
            
        } catch (IOException e) {
            currentlyPlayingSong = null;
            throw new IOException("Failed to play song: " + e.getMessage());
        }
    }

    private void playWithSystemCommand(String songPath) throws IOException {
        String os = System.getProperty("os.name").toLowerCase();
        ProcessBuilder pb;
        
        try {
            if (os.contains("win")) {
                // Windows - use 'start' command
                pb = new ProcessBuilder("cmd", "/c", "start", "\"Playing Song\"", "\"" + songPath + "\"");
            } else if (os.contains("mac")) {
                // macOS - use 'open' command
                pb = new ProcessBuilder("open", songPath);
            } else if (os.contains("nix") || os.contains("nux")) {
                // Linux - use 'xdg-open' command
                pb = new ProcessBuilder("xdg-open", songPath);
            } else {
                throw new IOException("Unsupported operating system: " + os);
            }
            
            // Start the process and add to queue
            Process process = pb.start();
            
            // Clean up old processes from queue
            cleanupProcessQueue();
            
            // Add new process to queue and set as current
            mediaProcessQueue.offer(process);
            currentMediaProcess = process;
            
            System.out.println("Started media player for: " + new File(songPath).getName());
            
        } catch (IOException e) {
            throw new IOException("Failed to start media player: " + e.getMessage());
        }
    }

    // Clean up finished processes from queue
    private void cleanupProcessQueue() {
        Queue<Process> activeProcesses = new LinkedList<>();
        while (!mediaProcessQueue.isEmpty()) {
            Process process = mediaProcessQueue.poll();
            if (process.isAlive()) {
                activeProcesses.offer(process);
            }
        }
        mediaProcessQueue = activeProcesses;
    }

    // Stop only the current song, not all media players - ENHANCED TO FORCE CLOSE EXTERNAL PLAYERS
    public void stopCurrentSong() {
        try {
            System.out.println("Stopping current song and closing external media players...");
            
            // First, try to destroy the current media process if we have a reference
            if (currentMediaProcess != null && currentMediaProcess.isAlive()) {
                currentMediaProcess.destroyForcibly();
                currentMediaProcess = null;
                System.out.println("Destroyed current media process");
            }
            
            // Force close external media players using Windows commands
            try {
                // Kill VLC if running
                ProcessBuilder pb1 = new ProcessBuilder("taskkill", "/F", "/IM", "vlc.exe");
                Process killVLC = pb1.start();
                killVLC.waitFor(1, java.util.concurrent.TimeUnit.SECONDS);
                System.out.println("Attempted to close VLC");
                
                // Kill Windows Media Player if running
                ProcessBuilder pb2 = new ProcessBuilder("taskkill", "/F", "/IM", "wmplayer.exe");
                Process killWMP = pb2.start();
                killWMP.waitFor(1, java.util.concurrent.TimeUnit.SECONDS);
                System.out.println("Attempted to close Windows Media Player");
                
                // Kill Media Player Classic if running
                ProcessBuilder pb3 = new ProcessBuilder("taskkill", "/F", "/IM", "mpc-hc.exe");
                Process killMPC = pb3.start();
                killMPC.waitFor(1, java.util.concurrent.TimeUnit.SECONDS);
                
                ProcessBuilder pb4 = new ProcessBuilder("taskkill", "/F", "/IM", "mpc-hc64.exe");
                Process killMPC64 = pb4.start();
                killMPC64.waitFor(1, java.util.concurrent.TimeUnit.SECONDS);
                System.out.println("Attempted to close Media Player Classic");
                
                // Kill any other common media players
                String[] otherPlayers = {"potplayer.exe", "winamp.exe", "foobar2000.exe"};
                for (String player : otherPlayers) {
                    try {
                        ProcessBuilder pb = new ProcessBuilder("taskkill", "/F", "/IM", player);
                        Process killPlayer = pb.start();
                        killPlayer.waitFor(500, java.util.concurrent.TimeUnit.MILLISECONDS);
                    } catch (Exception e) {
                        // Ignore individual failures
                    }
                }
                
            } catch (Exception e) {
                System.out.println("Error closing external media players: " + e.getMessage());
            }
            
            currentlyPlayingSong = null;
            
            // Clean up process queue
            cleanupProcessQueue();
            
            System.out.println("Stop operation completed");
            
        } catch (Exception e) {
            System.out.println("Note: Could not stop current media process: " + e.getMessage());
            // Still set to null to update UI state
            currentlyPlayingSong = null;
            currentMediaProcess = null;
        }
    }

    // Legacy method for compatibility
    public void stopVLC() throws IOException {
        stopCurrentSong();
    }

    // Get currently playing song
    public String getCurrentlyPlayingSong() {
        if (currentlyPlayingSong != null) {
            return new File(currentlyPlayingSong).getName();
        }
        return "No song currently playing";
    }

    // Check if a song is currently playing
    public boolean isPlaying() {
        return currentlyPlayingSong != null && 
               (currentMediaProcess == null || currentMediaProcess.isAlive());
    }

    // DSA method to get recently played songs as list
    public List<String> getRecentlyPlayedSongs() {
        List<String> songs = new ArrayList<>();
        Stack<String> tempStack = new Stack<>();
        
        // Get all songs from stack (most recent first)
        while (!recentlyPlayedStack.isEmpty()) {
            String song = recentlyPlayedStack.pop();
            songs.add(song);
            tempStack.push(song);
        }
        
        // Restore original stack
        while (!tempStack.isEmpty()) {
            recentlyPlayedStack.push(tempStack.pop());
        }
        
        return songs;
    }

    private void loadRecentlyPlayed() {
        File file = new File(RECENTLY_PLAYED_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            List<String> songs = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    songs.add(line.trim());
                }
            }
            
            // Load into stack (reverse order so most recent is on top)
            for (int i = songs.size() - 1; i >= 0; i--) {
                recentlyPlayedStack.push(songs.get(i));
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveRecentlyPlayed() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RECENTLY_PLAYED_FILE))) {
            Stack<String> tempStack = new Stack<>();
            
            // Write stack contents to file (reverse order for proper loading)
            while (!recentlyPlayedStack.isEmpty()) {
                String song = recentlyPlayedStack.pop();
                tempStack.push(song);
            }
            
            while (!tempStack.isEmpty()) {
                String song = tempStack.pop();
                writer.write(song);
                writer.newLine();
                recentlyPlayedStack.push(song);
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
