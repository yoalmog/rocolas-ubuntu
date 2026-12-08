package com.rockola.ui;

import com.rockola.db.DatabaseManager;
import com.rockola.media.MediaLibrary;
import com.rockola.model.AppConfig;
import com.rockola.model.MediaItem;
import com.rockola.player.BuiltInPlayer;
import com.rockola.player.SoundEffects;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Main JavaFX Jukebox application for Ubuntu/WSL with built-in audio/video playback,
 * folder cards, playback controls, and commercial coin/credit persistence.
 */
public class JukeboxApp extends Application {
    private DatabaseManager db;
    private AppConfig cfg;
    private final MediaLibrary library = new MediaLibrary();
    private final BuiltInPlayer player = new BuiltInPlayer();
    private final Random random = new Random();

    private int credits = 0;
    private Stage primaryStage;
    private boolean videoExpanded = false;
    private boolean seekingByUser = false;
    private String selectedFolder = null;

    private final Label creditsLabel = new Label();
    private final Label nowPlayingLabel = new Label("ממתין / Idle");
    private final Label alertLabel = new Label("");
    private final Label statsLabel = new Label("");
    private final TextField searchField = new TextField();
    private final TilePane folderTiles = new TilePane(10, 10);
    private final ListView<MediaItem> trackList = new ListView<>();
    private final ListView<MediaItem> queueList = new ListView<>();
    private final StackPane mediaPane = new StackPane();
    private final Label audioOverlayTitle = new Label("ROCKOLA UBUNTU");
    private final Label audioOverlaySub = new Label("בחר שיר או וידאו לניגון");
    private final VBox audioOverlayBox = new VBox(8, Icons.musicNote(42, "#fbbf24"), audioOverlayTitle, audioOverlaySub);

    private final Button pauseBtn = new Button();
    private final Slider seekSlider = new Slider(0, 100, 0);
    private final Label timeLabel = new Label("00:00 / 00:00");
    private final Slider volumeSlider = new Slider(0, 100, 85);

    private VBox leftBox;
    private VBox centerBox;
    private VBox rightBox;
    private VBox controlsBox;
    private VBox queueBox;
    private BorderPane rootLayout;
    private PauseTransition demoTimer;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        Path dbPath = Path.of(System.getProperty("user.home"), ".rockola-ubuntu", "rockola.db");
        dbPath.toFile().getParentFile().mkdirs();

        this.db = new DatabaseManager(dbPath);
        this.cfg = db.loadConfig();
        this.credits = db.getSavedCredits();
        player.setVolumePercent(cfg.getVolume());
        volumeSlider.setValue(cfg.getVolume());

        buildUi();
        reloadLibrary();
        updateCreditsLabel();
        setupDemoTimer();

        Scene scene = new Scene(rootLayout, 1320, 800);
        URL css = getClass().getResource("/styles/jukebox.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        scene.setOnKeyPressed(this::handleKeyPress);

        stage.setTitle("Rockola Ubuntu — ג'וקבוקס מובנה");
        stage.setScene(scene);
        stage.setMaximized(true);
        if (cfg.isFullscreen()) {
            stage.setFullScreen(true);
        }
        stage.show();
        trackList.requestFocus();
    }

    private void buildUi() {
        rootLayout = new BorderPane();

        // Top bar
        Label brand = new Label("ROCKOLA UBUNTU");
        brand.setGraphic(Icons.musicNote(22, "#fbbf24"));
        brand.setGraphicTextGap(8);
        brand.getStyleClass().add("brand-title");

        creditsLabel.getStyleClass().add("credits-badge");
        nowPlayingLabel.getStyleClass().add("now-playing");
        HBox.setHgrow(nowPlayingLabel, Priority.ALWAYS);

        alertLabel.getStyleClass().add("alert-banner");

        Button coinBtn = button("מטבע (C)", Icons.coin(18, "#ffffff"), "הכנס מטבע", "btn-coin");
        coinBtn.setOnAction(e -> insertCoin(false));

        Button expandBtn = button("הגדל וידאו (V)", Icons.expand(18, "#ffffff"), "הגדל או הקטן נגן וידאו", "btn-primary");
        expandBtn.setOnAction(e -> toggleVideoExpand());

        Button cfgBtn = button("הגדרות (F1)", Icons.settings(18, "#f8fafc"), "פתח הגדרות", "btn-secondary");
        cfgBtn.setOnAction(e -> openConfig());

        Button repBtn = button("דוחות (F2)", Icons.chart(18, "#f8fafc"), "פתח דוחות מטבעות", "btn-secondary");
        repBtn.setOnAction(e -> openReport());

        HBox topBar = new HBox(12, brand, creditsLabel, nowPlayingLabel, alertLabel, coinBtn, expandBtn, cfgBtn, repBtn);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        rootLayout.setTop(topBar);

        // Left: Search + Artist/Folder Cards
        searchField.setPromptText("חיפוש שיר או אמן... (Search)");
        searchField.getStyleClass().add("search-field");
        searchField.textProperty().addListener((obs, o, n) -> applySearch(n));
        searchField.setOnAction(e -> {
            if (!trackList.getItems().isEmpty()) {
                trackList.requestFocus();
                trackList.getSelectionModel().selectFirst();
            }
        });

        folderTiles.setPrefColumns(2);
        folderTiles.setPadding(new Insets(4));
        ScrollPane folderScroll = new ScrollPane(folderTiles);
        folderScroll.setFitToWidth(true);
        folderScroll.setStyle("-fx-background: #090d16; -fx-background-color: #090d16; -fx-border-color: transparent;");

        statsLabel.getStyleClass().add("stats-label");

        leftBox = new VBox(8, sectionTitle("תיקיות / אמנים (FOLDERS)"), searchField, folderScroll, statsLabel);
        leftBox.setPadding(new Insets(12));
        leftBox.setPrefWidth(340);
        VBox.setVgrow(folderScroll, Priority.ALWAYS);

        // Center: Custom Track List
        trackList.getStyleClass().add("jukebox-list");
        trackList.setCellFactory(lv -> new TrackCell());
        trackList.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                playSelectedTrack();
            }
        });

        Button playSelBtn = button("נגן / הוסף לתור (Enter)", Icons.play(18, "#ffffff"), "נגן או הוסף שיר לתור", "btn-primary");
        playSelBtn.setMaxWidth(Double.MAX_VALUE);
        playSelBtn.setOnAction(e -> playSelectedTrack());

        centerBox = new VBox(8, sectionTitle("שירים וקליפים (TRACKS)"), trackList, playSelBtn);
        centerBox.setPadding(new Insets(12, 6, 12, 6));
        VBox.setVgrow(trackList, Priority.ALWAYS);

        // Right: Built-in Player + Controls + Queue
        MediaView mv = player.getMediaView();
        mv.setPreserveRatio(true);
        mv.fitWidthProperty().bind(mediaPane.widthProperty().subtract(4));
        mv.fitHeightProperty().bind(mediaPane.heightProperty().subtract(4));

        audioOverlayTitle.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: 18px; -fx-font-weight: bold;");
        audioOverlaySub.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");
        audioOverlayBox.setAlignment(Pos.CENTER);
        audioOverlayBox.setPadding(new Insets(16));

        mediaPane.getStyleClass().add("media-box");
        mediaPane.getChildren().addAll(audioOverlayBox, mv);
        mediaPane.setPrefSize(450, 270);
        mediaPane.setMinHeight(230);

        // Controls bar
        pauseBtn.setGraphic(Icons.pause(18, "#f8fafc"));
        pauseBtn.setAccessibleText("השהה או המשך ניגון");
        pauseBtn.getStyleClass().add("btn-secondary");
        pauseBtn.setFocusTraversable(false);
        pauseBtn.setOnAction(e -> player.togglePause());

        Button nextBtn = button("", Icons.skipNext(18, "#f8fafc"), "דלג לשיר הבא", "btn-secondary");
        nextBtn.setOnAction(e -> player.skipNext());

        Button stopBtn = button("", Icons.stop(18, "#ffffff"), "עצור ניגון", "btn-danger");
        stopBtn.setOnAction(e -> player.stop());

        seekSlider.setMaxWidth(Double.MAX_VALUE);
        seekSlider.setAccessibleText("פס התקדמות השיר");
        HBox.setHgrow(seekSlider, Priority.ALWAYS);
        seekSlider.setOnMousePressed(e -> seekingByUser = true);
        seekSlider.setOnMouseReleased(e -> {
            Duration total = player.totalDurationProperty().get();
            if (total != null && total.toMillis() > 0) {
                player.seekTo(total.multiply(seekSlider.getValue() / 100.0));
            }
            seekingByUser = false;
        });

        timeLabel.getStyleClass().add("time-label");

        Label volIcon = new Label();
        volIcon.setGraphic(Icons.volume(18, "#94a3b8"));
        volIcon.setAccessibleText("עוצמת שמע");
        volumeSlider.setPrefWidth(105);
        volumeSlider.setAccessibleText("בקרת עוצמת שמע");
        volumeSlider.valueProperty().addListener((obs, o, n) -> player.setVolumePercent(n.intValue()));

        HBox transportRow = new HBox(8, pauseBtn, nextBtn, stopBtn, seekSlider, timeLabel);
        transportRow.setAlignment(Pos.CENTER_LEFT);
        HBox volumeRow = new HBox(8, volIcon, volumeSlider);
        volumeRow.setAlignment(Pos.CENTER_RIGHT);

        controlsBox = new VBox(6, transportRow, volumeRow);
        controlsBox.getStyleClass().add("player-controls");

        // Queue
        queueList.getStyleClass().add("jukebox-list");
        queueList.setItems(player.getQueue());
        queueList.setCellFactory(lv -> new QueueCell());
        queueBox = new VBox(6, sectionTitle("תור ניגון (UP NEXT)"), queueList);
        VBox.setVgrow(queueList, Priority.ALWAYS);
        VBox.setVgrow(queueBox, Priority.ALWAYS);

        rightBox = new VBox(10, sectionTitle("נגן מובנה (BUILT-IN PLAYER)"), mediaPane, controlsBox, queueBox);
        rightBox.setPadding(new Insets(12));
        rightBox.setPrefWidth(470);
        VBox.setVgrow(mediaPane, Priority.SOMETIMES);

        rootLayout.setLeft(leftBox);
        rootLayout.setCenter(centerBox);
        rootLayout.setRight(rightBox);

        // Bindings
        player.statusTextProperty().addListener((obs, o, status) -> nowPlayingLabel.setText(status));
        player.pausedProperty().addListener((obs, o, isPaused) ->
                pauseBtn.setGraphic(isPaused ? Icons.play(18, "#f8fafc") : Icons.pause(18, "#f8fafc")));
        player.currentTimeProperty().addListener((obs, o, cur) -> updateProgressUi(cur, player.totalDurationProperty().get()));
        player.totalDurationProperty().addListener((obs, o, tot) -> updateProgressUi(player.currentTimeProperty().get(), tot));
        player.currentTrackProperty().addListener((obs, o, item) -> {
            if (item == null) {
                audioOverlayTitle.setText("ROCKOLA UBUNTU");
                audioOverlaySub.setText("בחר שיר או וידאו לניגון");
                audioOverlayBox.setVisible(true);
            } else if (item.isVideo()) {
                audioOverlayBox.setVisible(false);
            } else {
                audioOverlayTitle.setText(item.title());
                audioOverlaySub.setText(item.folderName());
                audioOverlayBox.setVisible(true);
            }
            resetDemoTimer();
        });

        Label footer = new Label("חיצים: ניווט | Enter: נגן/הוסף | Space: השהה | C: הכנס מטבע | Del: הסר מהתור | V: הגדל וידאו | F1: הגדרות | F2: דוחות | F11: מסך מלא");
        footer.getStyleClass().add("footer-bar");
        footer.setMaxWidth(Double.MAX_VALUE);
        rootLayout.setBottom(footer);
    }

    private void updateProgressUi(Duration cur, Duration tot) {
        if (cur == null) cur = Duration.ZERO;
        if (tot == null || tot.isUnknown() || tot.toMillis() <= 0) {
            timeLabel.setText(formatTime(cur) + " / 00:00");
            if (!seekingByUser) {
                seekSlider.setValue(0);
            }
            return;
        }
        timeLabel.setText(formatTime(cur) + " / " + formatTime(tot));
        if (!seekingByUser) {
            seekSlider.setValue((cur.toMillis() / tot.toMillis()) * 100.0);
        }
    }

    private static String formatTime(Duration d) {
        int secs = (int) Math.max(0, d.toSeconds());
        return String.format("%02d:%02d", secs / 60, secs % 60);
    }

    private void reloadLibrary() {
        Map<String, String> formats = db.getEnabledFormats();
        library.scan(Path.of(cfg.getMediaPath()), formats);
        List<String> names = library.getFolderNames();
        Map<String, Integer> stats = library.getStats();
        statsLabel.setText("תיקיות: " + stats.get("folders") + " | שירים: " + stats.get("audio") + " | וידאו: " + stats.get("videos"));

        if (names.isEmpty()) {
            folderTiles.getChildren().clear();
            trackList.setItems(FXCollections.observableArrayList());
            alertLabel.setText("לא נמצאו קבצים בנתיב: " + cfg.getMediaPath());
            return;
        }
        alertLabel.setText("");
        if (selectedFolder == null || !names.contains(selectedFolder)) {
            selectedFolder = names.get(0);
        }
        renderFolderTiles(names);
        selectFolder(selectedFolder);
    }

    private void renderFolderTiles(List<String> names) {
        folderTiles.getChildren().clear();
        for (String name : names) {
            int count = library.getItemsInFolder(name).size();
            Label title = new Label(name);
            title.getStyleClass().add("folder-tile-title");
            title.setWrapText(true);

            Label sub = new Label(count + " קבצים");
            sub.getStyleClass().add("folder-tile-count");

            VBox tile = new VBox(4, title, sub);
            tile.setPrefWidth(145);
            tile.setMinHeight(62);
            tile.setFocusTraversable(true);
            tile.setAccessibleText(name + " (" + count + " קבצים)");
            tile.getStyleClass().add(name.equals(selectedFolder) ? "folder-tile-selected" : "folder-tile");
            tile.setOnMouseClicked(e -> selectFolder(name));
            tile.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                    selectFolder(name);
                    e.consume();
                }
            });
            folderTiles.getChildren().add(tile);
        }
    }

    private void selectFolder(String folder) {
        this.selectedFolder = folder;
        searchField.clear();
        renderFolderTiles(library.getFolderNames());
        trackList.setItems(FXCollections.observableArrayList(library.getItemsInFolder(folder)));
        if (!trackList.getItems().isEmpty()) {
            trackList.getSelectionModel().selectFirst();
        }
    }

    private void applySearch(String query) {
        if (query == null || query.isBlank()) {
            if (selectedFolder != null) {
                trackList.setItems(FXCollections.observableArrayList(library.getItemsInFolder(selectedFolder)));
            }
        } else {
            trackList.setItems(FXCollections.observableArrayList(library.search(query)));
            if (!trackList.getItems().isEmpty()) {
                trackList.getSelectionModel().selectFirst();
            }
        }
    }

    private void playSelectedTrack() {
        MediaItem selected = trackList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        if (!cfg.isFreePlay() && credits <= 0) {
            SoundEffects.playError();
            alertLabel.setText("הכנס מטבע! / INSERT COIN");
            return;
        }
        if (!cfg.isFreePlay()) {
            credits--;
            db.saveCredits(credits);
            updateCreditsLabel();
        }
        alertLabel.setText("");
        SoundEffects.playSelect();
        player.enqueue(selected);
        resetDemoTimer();
    }

    private void insertCoin(boolean freePulse) {
        int added = cfg.getCreditPerCoin();
        credits += added;
        db.saveCredits(credits);
        if (!freePulse) {
            db.recordCoin(1, added);
        }
        updateCreditsLabel();
        alertLabel.setText("");
        SoundEffects.playCoin();
    }

    private void updateCreditsLabel() {
        creditsLabel.getStyleClass().removeAll("credits-badge", "credits-badge-empty");
        if (cfg.isFreePlay()) {
            creditsLabel.setText("FREE PLAY");
            creditsLabel.getStyleClass().add("credits-badge");
        } else {
            creditsLabel.setText("קרדיטים: " + credits);
            creditsLabel.getStyleClass().add(credits > 0 ? "credits-badge" : "credits-badge-empty");
        }
    }

    private void toggleVideoExpand() {
        videoExpanded = !videoExpanded;
        if (videoExpanded) {
            rootLayout.setLeft(null);
            rootLayout.setRight(null);
            VBox expanded = new VBox(10, mediaPane, controlsBox);
            expanded.setPadding(new Insets(12));
            VBox.setVgrow(mediaPane, Priority.ALWAYS);
            rootLayout.setCenter(expanded);
        } else {
            rightBox.getChildren().setAll(
                    sectionTitle("נגן מובנה (BUILT-IN PLAYER)"),
                    mediaPane,
                    controlsBox,
                    queueBox
            );
            rootLayout.setLeft(leftBox);
            rootLayout.setCenter(centerBox);
            rootLayout.setRight(rightBox);
        }
    }

    private void openConfig() {
        if (PasswordPrompt.verify(primaryStage, "הגדרות מערכת", cfg.getPwdConfig())) {
            if (ConfigDialog.show(primaryStage, db, cfg)) {
                this.cfg = db.loadConfig();
                player.setVolumePercent(cfg.getVolume());
                volumeSlider.setValue(cfg.getVolume());
                primaryStage.setFullScreen(cfg.isFullscreen());
                reloadLibrary();
                updateCreditsLabel();
                setupDemoTimer();
            }
        }
    }

    private void openReport() {
        if (PasswordPrompt.verify(primaryStage, "דוחות מטבעות", cfg.getPwdReport())) {
            ReportDialog.show(primaryStage, db);
        }
    }

    private void setupDemoTimer() {
        if (demoTimer != null) {
            demoTimer.stop();
        }
        if (!cfg.isDemoEnabled()) {
            return;
        }
        demoTimer = new PauseTransition(Duration.seconds(cfg.getDemoIntervalSec()));
        demoTimer.setOnFinished(e -> {
            if (player.currentTrackProperty().get() == null && player.getQueue().isEmpty()) {
                List<MediaItem> all = library.getAllItems();
                if (!all.isEmpty()) {
                    player.playNow(all.get(random.nextInt(all.size())));
                }
            }
        });
        demoTimer.playFromStart();
    }

    private void resetDemoTimer() {
        if (demoTimer != null && cfg.isDemoEnabled()) {
            demoTimer.playFromStart();
        }
    }

    private void handleKeyPress(KeyEvent e) {
        if (searchField.isFocused() && (e.getCode().isLetterKey() || e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.BACK_SPACE)) {
            return;
        }
        String code = e.getCode().name();
        if (code.equals(cfg.getKeyCoin())) {
            insertCoin(false);
            e.consume();
        } else if (code.equals(cfg.getKeyFreeCredit())) {
            insertCoin(true);
            e.consume();
        } else if (code.equals(cfg.getKeyConfig())) {
            openConfig();
            e.consume();
        } else if (code.equals(cfg.getKeyReport())) {
            openReport();
            e.consume();
        } else if (code.equals(cfg.getKeyDelete())) {
            player.removeLastQueued();
            e.consume();
        } else if (code.equals(cfg.getKeyPlay())) {
            playSelectedTrack();
            e.consume();
        } else if (e.getCode() == KeyCode.SPACE) {
            player.togglePause();
            e.consume();
        } else if (code.equals("V")) {
            toggleVideoExpand();
            e.consume();
        } else if (code.equals("F11")) {
            primaryStage.setFullScreen(!primaryStage.isFullScreen());
            e.consume();
        }
    }

    private static Label sectionTitle(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section-title");
        return l;
    }

    private static Button button(String text, javafx.scene.Node icon, String accessibleText, String styleClass) {
        Button b = new Button(text, icon);
        b.setGraphicTextGap(6);
        b.setAccessibleText(accessibleText);
        b.getStyleClass().add(styleClass);
        b.setFocusTraversable(false);
        return b;
    }

    private final class TrackCell extends ListCell<MediaItem> {
        @Override
        protected void updateItem(MediaItem item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            Label badge = new Label(item.isVideo() ? "VIDEO" : "AUDIO");
            badge.getStyleClass().add(item.isVideo() ? "badge-video" : "badge-audio");

            Label title = new Label(item.title());
            title.setStyle("-fx-text-fill: inherit; -fx-font-size: 14px; -fx-font-weight: bold;");
            HBox.setHgrow(title, Priority.ALWAYS);

            Label ext = new Label(item.extension().toUpperCase());
            ext.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");

            HBox row = new HBox(10, badge, title, ext);
            row.setAlignment(Pos.CENTER_LEFT);
            setText(null);
            setGraphic(row);
        }
    }

    private final class QueueCell extends ListCell<MediaItem> {
        @Override
        protected void updateItem(MediaItem item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            Label idx = new Label((getIndex() + 1) + ".");
            idx.setStyle("-fx-text-fill: #fbbf24; -fx-font-weight: bold;");

            Label title = new Label(item.title());
            title.setStyle("-fx-text-fill: inherit; -fx-font-size: 13px;");
            HBox.setHgrow(title, Priority.ALWAYS);

            Button remove = new Button();
            remove.setGraphic(Icons.close(14, "#ffffff"));
            remove.setAccessibleText("הסר מהתור");
            remove.getStyleClass().addAll("btn-danger", "btn-icon-compact");
            remove.setFocusTraversable(false);
            remove.setOnAction(e -> player.removeAt(getIndex()));

            HBox row = new HBox(8, idx, title, remove);
            row.setAlignment(Pos.CENTER_LEFT);
            setText(null);
            setGraphic(row);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
