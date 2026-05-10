import javax.swing.*;
import java.awt.*;
import java.awt.event.*; 
import java.io.File;
import java.io.IOException;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class MusicPlayerGUI extends JFrame {
    private MusicPlayerLogic logic;
    private PlaylistManager playlistManager;
    private static final String ALL_SONGS_PLAYLIST = "All Songs";

    private RotatingDiscPanel discPanel;
    private JLabel playingLabel;
    private JButton stopButton;
    
    // Enhanced theme colors
    private static final Color TEAL_PRIMARY = new Color(0, 173, 181);
    private static final Color TEAL_HOVER = new Color(0, 153, 161);
    private static final Color RED_PRIMARY = new Color(220, 60, 60);
    private static final Color RED_HOVER = new Color(200, 40, 40);
    private static final Color DARK_BG = new Color(28, 34, 41);
    private static final Color LIGHT_GRAY = new Color(100, 100, 100);
    private static final Color HEADING_COLOR = new Color(0, 120, 140);
    private static final Color DIALOG_BG = new Color(248, 249, 250);
    private static final Color BORDER_COLOR = new Color(220, 220, 220);

    public MusicPlayerGUI() {
        playlistManager = new PlaylistManager();
        logic = new MusicPlayerLogic();
        
        // Initialize the main "All Songs" playlist
        try {
            playlistManager.initializeAllSongsPlaylist();
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        initializeGUI();
    }

    private void initializeGUI() {
        setTitle("Music Player - DSA Project");
        setSize(950, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Enhanced side panel
        JPanel sidePanel = new JPanel(new GridLayout(6, 1, 10, 10));
        sidePanel.setBackground(DARK_BG);
        sidePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] buttons = {
            "1. Import Song",
            "2. My Playlists", 
            "3. Delete Song",
            "4. Search Song",
            "5. Recently Played",
            "6. Exit"
        };

        for (String label : buttons) {
            JButton btn = new JButton(label);
            styleEnhancedTealButton(btn);
            btn.addActionListener(e -> handleButton(label));
            sidePanel.add(btn);
        }

        add(sidePanel, BorderLayout.WEST);

        // Enhanced main panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        // Main heading
        JLabel headingLabel = new JLabel("Music Player");
        headingLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        headingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headingLabel.setForeground(HEADING_COLOR);

        // Add the requested subheading
        JLabel subheadingLabel = new JLabel("Data Structures and Algorithm Semester Project");
        subheadingLabel.setFont(new Font("Segoe UI", Font.ITALIC, 18));
        subheadingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        subheadingLabel.setForeground(LIGHT_GRAY);

        mainPanel.add(headingLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        mainPanel.add(subheadingLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        discPanel = new RotatingDiscPanel("disc.png");
        discPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(discPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        playingLabel = new JLabel("No song is playing", SwingConstants.CENTER);
        playingLabel.setFont(new Font("Segoe UI", Font.ITALIC, 20));
        playingLabel.setForeground(LIGHT_GRAY);
        playingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(playingLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        stopButton = new JButton("Stop");
        styleEnhancedRedButton(stopButton);
        stopButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        stopButton.setMaximumSize(new Dimension(140, 45));
        stopButton.addActionListener(e -> stopPlayback());
        mainPanel.add(stopButton);

        add(mainPanel, BorderLayout.CENTER);
    }

    private void styleEnhancedTealButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setBackground(TEAL_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(TEAL_PRIMARY, 1),
            BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));
        
        // Enhanced hover effects
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(TEAL_HOVER);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TEAL_HOVER, 1),
                    BorderFactory.createEmptyBorder(10, 18, 10, 18)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(TEAL_PRIMARY);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TEAL_PRIMARY, 1),
                    BorderFactory.createEmptyBorder(10, 18, 10, 18)
                ));
            }
        });
    }

    private void styleEnhancedRedButton(JButton btn) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setBackground(RED_PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(RED_PRIMARY, 1),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        
        // Enhanced hover effects
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(RED_HOVER);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(RED_HOVER, 1),
                    BorderFactory.createEmptyBorder(12, 20, 12, 20)
                ));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(RED_PRIMARY);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(RED_PRIMARY, 1),
                    BorderFactory.createEmptyBorder(12, 20, 12, 20)
                ));
            }
        });
    }

    // Enhanced dialog creation method
    private JDialog createStyledDialog(String title, int width, int height) {
        JDialog dialog = new JDialog(this, title, true);
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(DIALOG_BG);
        dialog.setResizable(false);
        
        // Add subtle shadow effect
        dialog.getRootPane().setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        return dialog;
    }

    // Enhanced list styling
    private void styleList(JList<?> list) {
        list.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        list.setBackground(Color.WHITE);
        list.setSelectionBackground(TEAL_PRIMARY);
        list.setSelectionForeground(Color.WHITE);
        list.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        list.setFixedCellHeight(30);
    }

    // Enhanced scroll pane styling
    private JScrollPane createStyledScrollPane(Component component, int width, int height) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setPreferredSize(new Dimension(width, height));
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    private void handleButton(String label) {
        try {
            switch (label) {
                case "1. Import Song":
                    importSongDialog();
                    break;
                case "2. My Playlists":
                    showPlaylistsDialog();
                    break;
                case "3. Delete Song":
                    deleteSongDialog();
                    break;
                case "4. Search Song":
                    searchSongDialog();
                    break;
                case "5. Recently Played":
                    recentlyPlayedDialog();
                    break;
                case "6. Exit":
                    System.exit(0);
                    break;
            }
        } catch (IOException ex) {
            showStyledErrorDialog("Error: " + ex.getMessage());
        }
    }

    private void showStyledErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void importSongDialog() throws IOException {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Audio Files", "mp3", "wav", "aac", "flac", "m4a", "ogg"));
        
        // Style the file chooser
        chooser.setBackground(DIALOG_BG);
        
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            logic.addSongToAllSongs(file);
            
            JOptionPane.showMessageDialog(this, 
                "Song imported successfully: " + file.getName(), 
                "Import Successful", 
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showPlaylistsDialog() throws IOException {
        List<String> playlists = playlistManager.getAllPlaylists();
        if (playlists.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No playlists found.", 
                "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = createStyledDialog("Select Playlist", 500, 400);
        dialog.setLayout(new BorderLayout(10, 10));

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(DIALOG_BG);
        JLabel titleLabel = new JLabel("Choose a Playlist");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(HEADING_COLOR);
        titlePanel.add(titleLabel);
        dialog.add(titlePanel, BorderLayout.NORTH);

        JList<String> playlistList = new JList<>(playlists.toArray(new String[0]));
        playlistList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleList(playlistList);
        
        JScrollPane scroll = createStyledScrollPane(playlistList, 450, 250);
        dialog.add(scroll, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(DIALOG_BG);
        
        JButton selectButton = new JButton("Select");
        JButton cancelButton = new JButton("Cancel");
        
        styleEnhancedTealButton(selectButton);
        styleEnhancedTealButton(cancelButton);
        
        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        selectButton.addActionListener(e -> {
            String selectedPlaylist = playlistList.getSelectedValue();
            if (selectedPlaylist != null) {
                dialog.dispose();
                try {
                    if (selectedPlaylist.equals(ALL_SONGS_PLAYLIST)) {
                        showAllSongsDialog();
                    } else {
                        showSubPlaylistDialog(selectedPlaylist);
                    }
                } catch (IOException ex) {
                    showStyledErrorDialog("Error loading playlist: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a playlist.", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

    private void showAllSongsDialog() throws IOException {
        List<String> songs = playlistManager.loadPlaylistSongs(ALL_SONGS_PLAYLIST);
        if (songs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No songs in All Songs playlist.", 
                "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = createStyledDialog("All Songs", 600, 500);
        dialog.setLayout(new BorderLayout(10, 10));

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(DIALOG_BG);
        JLabel titleLabel = new JLabel("All Songs (" + songs.size() + " tracks)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(HEADING_COLOR);
        titlePanel.add(titleLabel);
        dialog.add(titlePanel, BorderLayout.NORTH);

        // Create a list of song names (without full path)
        List<String> songNames = new ArrayList<>();
        for (String songPath : songs) {
            songNames.add(new File(songPath).getName());
        }

        JList<String> songList = new JList<>(songNames.toArray(new String[0]));
        songList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleList(songList);
        
        JScrollPane scroll = createStyledScrollPane(songList, 550, 320);
        dialog.add(scroll, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(DIALOG_BG);
        
        JButton playButton = new JButton("Play Song");
        JButton addToPlaylistButton = new JButton("Add to Playlist");
        JButton backButton = new JButton("Back");
        
        styleEnhancedTealButton(playButton);
        styleEnhancedTealButton(addToPlaylistButton);
        styleEnhancedTealButton(backButton);
        
        buttonPanel.add(playButton);
        buttonPanel.add(addToPlaylistButton);
        buttonPanel.add(backButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        playButton.addActionListener(e -> {
            String selectedSong = songList.getSelectedValue();
            if (selectedSong != null) {
                try {
                    String fullPath = findFullPathByName(songs, selectedSong);
                    if (fullPath != null) {
                        logic.stopCurrentSong();
                        logic.playSong(fullPath);
                        logic.pushToRecentlyPlayed(fullPath);
                        playingLabel.setText("Now Playing: " + selectedSong);
                        discPanel.startRotation();
                        dialog.dispose();
                    }
                } catch (IOException ex) {
                    showStyledErrorDialog("Error playing song: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a song to play.", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        addToPlaylistButton.addActionListener(e -> {
            String selectedSong = songList.getSelectedValue();
            if (selectedSong != null) {
                try {
                    String fullPath = findFullPathByName(songs, selectedSong);
                    if (fullPath != null) {
                        dialog.dispose();
                        showAddToPlaylistDialog(fullPath, selectedSong);
                    }
                } catch (IOException ex) {
                    showStyledErrorDialog("Error: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a song to add to playlist.", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        backButton.addActionListener(e -> {
            dialog.dispose();
            try {
                showPlaylistsDialog();
            } catch (IOException ex) {
                showStyledErrorDialog("Error: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    private void showSubPlaylistDialog(String playlistName) throws IOException {
        List<String> songs = playlistManager.loadPlaylistSongs(playlistName);
        if (songs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No songs in " + playlistName + " playlist.", 
                "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = createStyledDialog(playlistName, 600, 500);
        dialog.setLayout(new BorderLayout(10, 10));

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(DIALOG_BG);
        JLabel titleLabel = new JLabel(playlistName + " (" + songs.size() + " tracks)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(HEADING_COLOR);
        titlePanel.add(titleLabel);
        dialog.add(titlePanel, BorderLayout.NORTH);

        List<String> songNames = new ArrayList<>();
        for (String songPath : songs) {
            songNames.add(new File(songPath).getName());
        }

        JList<String> songList = new JList<>(songNames.toArray(new String[0]));
        songList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleList(songList);
        
        JScrollPane scroll = createStyledScrollPane(songList, 550, 320);
        dialog.add(scroll, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(DIALOG_BG);
        
        JButton playButton = new JButton("Play Song");
        JButton backButton = new JButton("Back");
        
        styleEnhancedTealButton(playButton);
        styleEnhancedTealButton(backButton);
        
        buttonPanel.add(playButton);
        buttonPanel.add(backButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        playButton.addActionListener(e -> {
            String selectedSong = songList.getSelectedValue();
            if (selectedSong != null) {
                try {
                    String fullPath = findFullPathByName(songs, selectedSong);
                    if (fullPath != null) {
                        logic.stopCurrentSong();
                        logic.playSong(fullPath);
                        logic.pushToRecentlyPlayed(fullPath);
                        playingLabel.setText("Now Playing: " + selectedSong);
                        discPanel.startRotation();
                        dialog.dispose();
                    }
                } catch (IOException ex) {
                    showStyledErrorDialog("Error playing song: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a song to play.", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        backButton.addActionListener(e -> {
            dialog.dispose();
            try {
                showPlaylistsDialog();
            } catch (IOException ex) {
                showStyledErrorDialog("Error: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    private void showAddToPlaylistDialog(String songPath, String songName) throws IOException {
        List<String> playlists = playlistManager.getAllPlaylists();
        playlists.remove(ALL_SONGS_PLAYLIST);

        JDialog dialog = createStyledDialog("Add to Playlist", 500, 350);
        dialog.setLayout(new BorderLayout(10, 10));

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(DIALOG_BG);
        JLabel titleLabel = new JLabel("Add \"" + songName + "\" to Playlist");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(HEADING_COLOR);
        titlePanel.add(titleLabel);
        dialog.add(titlePanel, BorderLayout.NORTH);
        
        if (!playlists.isEmpty()) {
            JList<String> playlistList = new JList<>(playlists.toArray(new String[0]));
            playlistList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            styleList(playlistList);
            
            JScrollPane scroll = createStyledScrollPane(playlistList, 450, 200);
            dialog.add(scroll, BorderLayout.CENTER);
        } else {
            JLabel noPlaylistLabel = new JLabel("No custom playlists available. Create a new one below.");
            noPlaylistLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            noPlaylistLabel.setHorizontalAlignment(SwingConstants.CENTER);
            noPlaylistLabel.setForeground(LIGHT_GRAY);
            dialog.add(noPlaylistLabel, BorderLayout.CENTER);
        }

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(DIALOG_BG);
        
        JButton addToExistingButton = new JButton("Add to Selected");
        JButton createNewButton = new JButton("Create New Playlist");
        JButton cancelButton = new JButton("Cancel");
        
        styleEnhancedTealButton(addToExistingButton);
        styleEnhancedTealButton(createNewButton);
        styleEnhancedTealButton(cancelButton);
        
        if (!playlists.isEmpty()) {
            buttonPanel.add(addToExistingButton);
        }
        buttonPanel.add(createNewButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        if (!playlists.isEmpty()) {
            JList<String> playlistList = (JList<String>) ((JScrollPane) dialog.getContentPane().getComponent(1)).getViewport().getView();
            addToExistingButton.addActionListener(e -> {
                String selectedPlaylist = playlistList.getSelectedValue();
                if (selectedPlaylist != null) {
                    try {
                        playlistManager.addSongToPlaylist(selectedPlaylist, songPath);
                        JOptionPane.showMessageDialog(dialog, 
                            "\"" + songName + "\" added to " + selectedPlaylist + " successfully!", 
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                    } catch (IOException ex) {
                        showStyledErrorDialog("Error: " + ex.getMessage());
                    }
                } else {
                    JOptionPane.showMessageDialog(dialog, "Please select a playlist.", 
                        "Warning", JOptionPane.WARNING_MESSAGE);
                }
            });
        }

        createNewButton.addActionListener(e -> {
            String newPlaylistName = JOptionPane.showInputDialog(dialog, 
                "Enter new playlist name:", "Create Playlist", JOptionPane.PLAIN_MESSAGE);
            if (newPlaylistName != null && !newPlaylistName.trim().isEmpty()) {
                try {
                    playlistManager.createNewPlaylist(newPlaylistName.trim());
                    playlistManager.addSongToPlaylist(newPlaylistName.trim(), songPath);
                    JOptionPane.showMessageDialog(dialog, 
                        "\"" + songName + "\" added to new playlist \"" + newPlaylistName.trim() + "\" successfully!", 
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                } catch (IOException ex) {
                    showStyledErrorDialog("Error: " + ex.getMessage());
                }
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private String findFullPathByName(List<String> songPaths, String songName) {
        for (String path : songPaths) {
            if (new File(path).getName().equals(songName)) {
                return path;
            }
        }
        return null;
    }

    private void deleteSongDialog() throws IOException {
        List<String> playlists = playlistManager.getAllPlaylists();
        if (playlists.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No playlists found.", 
                "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = createStyledDialog("Delete Song", 500, 400);
        dialog.setLayout(new BorderLayout(10, 10));

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(DIALOG_BG);
        JLabel titleLabel = new JLabel("Select Playlist to Delete From");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(HEADING_COLOR);
        titlePanel.add(titleLabel);
        dialog.add(titlePanel, BorderLayout.NORTH);

        JList<String> playlistList = new JList<>(playlists.toArray(new String[0]));
        playlistList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleList(playlistList);
        
        JScrollPane scroll = createStyledScrollPane(playlistList, 450, 250);
        dialog.add(scroll, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(DIALOG_BG);
        
        JButton selectButton = new JButton("Select");
        JButton cancelButton = new JButton("Cancel");
        
        styleEnhancedTealButton(selectButton);
        styleEnhancedTealButton(cancelButton);
        
        buttonPanel.add(selectButton);
        buttonPanel.add(cancelButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        selectButton.addActionListener(e -> {
            String selectedPlaylist = playlistList.getSelectedValue();
            if (selectedPlaylist != null) {
                dialog.dispose();
                try {
                    showDeleteSongFromPlaylistDialog(selectedPlaylist);
                } catch (IOException ex) {
                    showStyledErrorDialog("Error: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a playlist.", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }

    private void showDeleteSongFromPlaylistDialog(String playlistName) throws IOException {
        List<String> songs = playlistManager.loadPlaylistSongs(playlistName);
        if (songs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No songs in " + playlistName + " playlist.", 
                "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = createStyledDialog("Delete from " + playlistName, 600, 500);
        dialog.setLayout(new BorderLayout(10, 10));

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(DIALOG_BG);
        JLabel titleLabel = new JLabel("Select Song to Delete from " + playlistName);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(HEADING_COLOR);
        titlePanel.add(titleLabel);
        dialog.add(titlePanel, BorderLayout.NORTH);

        List<String> songNames = new ArrayList<>();
        for (String songPath : songs) {
            songNames.add(new File(songPath).getName());
        }

        JList<String> songList = new JList<>(songNames.toArray(new String[0]));
        songList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleList(songList);
        
        JScrollPane scroll = createStyledScrollPane(songList, 550, 320);
        dialog.add(scroll, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(DIALOG_BG);
        
        JButton deleteButton = new JButton("Delete");
        JButton backButton = new JButton("Back");
        
        styleEnhancedRedButton(deleteButton);
        styleEnhancedTealButton(backButton);
        
        buttonPanel.add(deleteButton);
        buttonPanel.add(backButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        deleteButton.addActionListener(e -> {
            String selectedSong = songList.getSelectedValue();
            if (selectedSong != null) {
                int confirm = JOptionPane.showConfirmDialog(dialog, 
                    "Are you sure you want to delete \"" + selectedSong + "\" from " + playlistName + "?", 
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                
                if (confirm == JOptionPane.YES_OPTION) {
                    try {
                        String fullPath = findFullPathByName(songs, selectedSong);
                        if (fullPath != null) {
                            playlistManager.removeSongFromPlaylist(playlistName, fullPath);
                            
                            if (playlistName.equals(ALL_SONGS_PLAYLIST)) {
                                List<String> allPlaylists = playlistManager.getAllPlaylists();
                                for (String playlist : allPlaylists) {
                                    if (!playlist.equals(ALL_SONGS_PLAYLIST)) {
                                        playlistManager.removeSongFromPlaylist(playlist, fullPath);
                                    }
                                }
                                JOptionPane.showMessageDialog(dialog, 
                                    "\"" + selectedSong + "\" deleted from all playlists successfully.", 
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(dialog, 
                                    "\"" + selectedSong + "\" deleted from " + playlistName + " successfully.", 
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                            }
                            dialog.dispose();
                        }
                    } catch (IOException ex) {
                        showStyledErrorDialog("Error deleting song: " + ex.getMessage());
                    }
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a song to delete.", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        backButton.addActionListener(e -> {
            dialog.dispose();
            try {
                deleteSongDialog();
            } catch (IOException ex) {
                showStyledErrorDialog("Error: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    private void searchSongDialog() throws IOException {
        String searchTerm = JOptionPane.showInputDialog(this, 
            "Enter song name to search:", "Search Songs", JOptionPane.PLAIN_MESSAGE);
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            List<String> allSongs = playlistManager.loadPlaylistSongs(ALL_SONGS_PLAYLIST);
            List<String> matchingSongs = new ArrayList<>();
            
            for (String songPath : allSongs) {
                String songName = new File(songPath).getName();
                if (songName.toLowerCase().contains(searchTerm.toLowerCase())) {
                    matchingSongs.add(songName);
                }
            }
            
            if (matchingSongs.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No songs found matching: \"" + searchTerm + "\"", 
                    "Search Results", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JDialog dialog = createStyledDialog("Search Results", 550, 450);
                dialog.setLayout(new BorderLayout(10, 10));

                // Title panel
                JPanel titlePanel = new JPanel();
                titlePanel.setBackground(DIALOG_BG);
                JLabel titleLabel = new JLabel("Found " + matchingSongs.size() + " song(s) matching \"" + searchTerm + "\"");
                titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                titleLabel.setForeground(HEADING_COLOR);
                titlePanel.add(titleLabel);
                dialog.add(titlePanel, BorderLayout.NORTH);
                
                StringBuilder result = new StringBuilder();
                for (int i = 0; i < matchingSongs.size(); i++) {
                    result.append((i + 1)).append(". ").append(matchingSongs.get(i)).append("\n");
                }
                
                JTextArea area = new JTextArea(result.toString());
                area.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                area.setEditable(false);
                area.setBackground(Color.WHITE);
                area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
                
                JScrollPane scroll = createStyledScrollPane(area, 500, 300);
                dialog.add(scroll, BorderLayout.CENTER);
                
                // Button panel
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
                buttonPanel.setBackground(DIALOG_BG);
                
                JButton closeButton = new JButton("Close");
                styleEnhancedTealButton(closeButton);
                closeButton.addActionListener(e -> dialog.dispose());
                
                buttonPanel.add(closeButton);
                dialog.add(buttonPanel, BorderLayout.SOUTH);
                
                dialog.setVisible(true);
            }
        }
    }

    private void recentlyPlayedDialog() {
        List<String> recentSongs = logic.getRecentlyPlayedSongs();
        if (recentSongs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No recently played songs.", 
                "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = createStyledDialog("Recently Played", 600, 500);
        dialog.setLayout(new BorderLayout(10, 10));

        // Title panel
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(DIALOG_BG);
        JLabel titleLabel = new JLabel("Recently Played (" + recentSongs.size() + " tracks)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(HEADING_COLOR);
        titlePanel.add(titleLabel);
        dialog.add(titlePanel, BorderLayout.NORTH);

        List<String> songNames = new ArrayList<>();
        for (String songPath : recentSongs) {
            songNames.add(new File(songPath).getName());
        }

        JList<String> songList = new JList<>(songNames.toArray(new String[0]));
        songList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        styleList(songList);
        
        JScrollPane scroll = createStyledScrollPane(songList, 550, 320);
        dialog.add(scroll, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(DIALOG_BG);
        
        JButton playButton = new JButton("Play Song");
        JButton closeButton = new JButton("Close");
        
        styleEnhancedTealButton(playButton);
        styleEnhancedTealButton(closeButton);
        
        buttonPanel.add(playButton);
        buttonPanel.add(closeButton);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        playButton.addActionListener(e -> {
            String selectedSong = songList.getSelectedValue();
            if (selectedSong != null) {
                try {
                    String fullPath = findFullPathByName(recentSongs, selectedSong);
                    if (fullPath != null) {
                        logic.stopCurrentSong();
                        logic.playSong(fullPath);
                        logic.pushToRecentlyPlayed(fullPath);
                        playingLabel.setText("Now Playing: " + selectedSong);
                        discPanel.startRotation();
                        dialog.dispose();
                    }
                } catch (IOException ex) {
                    showStyledErrorDialog("Error playing song: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Please select a song to play.", 
                    "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });

        closeButton.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    private void stopPlayback() {
        discPanel.stopRotation();
        playingLabel.setText("No song is playing");
        logic.stopCurrentSong();
    }

    private class RotatingDiscPanel extends JPanel {
        private BufferedImage discImage;
        private double angle = 0;
        private Timer timer;
        private int imgW = 0, imgH = 0;

        public RotatingDiscPanel(String imagePath) {
            try {
                File imageFile = new File(imagePath);
                if (imageFile.exists()) {
                    discImage = ImageIO.read(imageFile);
                }
                if (discImage != null) {
                    imgW = discImage.getWidth();
                    imgH = discImage.getHeight();
                    setPreferredSize(new Dimension(imgW + 20, imgH + 20));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            setOpaque(false);

            timer = new Timer(33, e -> {
                angle += Math.toRadians(5);
                if (angle > 2 * Math.PI) angle -= 2 * Math.PI;
                repaint();
            });
        }

        public void startRotation() {
            if (!timer.isRunning()) timer.start();
        }

        public void stopRotation() {
            if (timer.isRunning()) timer.stop();
            angle = 0;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (discImage != null) {
                Graphics2D g2d = (Graphics2D) g.create();
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                int x = cx - imgW / 2;
                int y = cy - imgH / 2;
                AffineTransform at = AffineTransform.getTranslateInstance(x, y);
                at.rotate(angle, imgW / 2.0, imgH / 2.0);
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.drawImage(discImage, at, null);
                g2d.dispose();
            }
        }
    }

    public static void main(String[] args) {
        // Set system look and feel for better appearance
        try {
            UIManager.setLookAndFeel(UIManager.getLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            MusicPlayerGUI gui = new MusicPlayerGUI();
            gui.setVisible(true);
        });
    }
}