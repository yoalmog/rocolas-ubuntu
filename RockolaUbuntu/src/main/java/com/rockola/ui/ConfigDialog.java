package com.rockola.ui;

import com.rockola.db.DatabaseManager;
import com.rockola.model.AppConfig;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Window;

import java.io.File;

/**
 * Administrator configuration dialog backed by SQLite {@code config} and {@code teclado} tables.
 */
public final class ConfigDialog {
    private ConfigDialog() {}

    public static boolean show(Window owner, DatabaseManager db, AppConfig cfg) {
        Dialog<Boolean> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle("Configuración / Settings");
        dialog.setResizable(true);

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        // General tab
        GridPane gen = new GridPane();
        gen.setHgap(10);
        gen.setVgap(10);
        gen.setPadding(new Insets(14));

        TextField mediaPathField = new TextField(cfg.getMediaPath());
        mediaPathField.setPrefWidth(320);
        Button browseBtn = new Button("Browse...");
        browseBtn.setOnAction(e -> {
            DirectoryChooser dc = new DirectoryChooser();
            File cur = new File(mediaPathField.getText());
            if (cur.isDirectory()) {
                dc.setInitialDirectory(cur);
            }
            File chosen = dc.showDialog(owner);
            if (chosen != null) {
                mediaPathField.setText(chosen.getAbsolutePath());
            }
        });

        Spinner<Integer> creditSpinner = new Spinner<>(1, 50, cfg.getCreditPerCoin());
        CheckBox freePlayCheck = new CheckBox("Free Play (no coins required)");
        freePlayCheck.setSelected(cfg.isFreePlay());

        CheckBox fullscreenCheck = new CheckBox("Start in Fullscreen");
        fullscreenCheck.setSelected(cfg.isFullscreen());

        CheckBox demoCheck = new CheckBox("Enable Idle Demo Playback");
        demoCheck.setSelected(cfg.isDemoEnabled());
        Spinner<Integer> demoSecSpinner = new Spinner<>(15, 3600, cfg.getDemoIntervalSec(), 15);

        Slider volSlider = new Slider(0, 100, cfg.getVolume());
        volSlider.setShowTickLabels(true);
        volSlider.setShowTickMarks(true);

        PasswordField pwdCfgField = new PasswordField();
        pwdCfgField.setText(cfg.getPwdConfig());
        PasswordField pwdRepField = new PasswordField();
        pwdRepField.setText(cfg.getPwdReport());

        int r = 0;
        gen.add(new Label("Media Folder:"), 0, r);
        gen.add(new HBox(6, mediaPathField, browseBtn), 1, r++);
        gen.add(new Label("Credits per Coin:"), 0, r);
        gen.add(creditSpinner, 1, r++);
        gen.add(freePlayCheck, 1, r++);
        gen.add(fullscreenCheck, 1, r++);
        gen.add(demoCheck, 1, r++);
        gen.add(new Label("Demo Idle Delay (sec):"), 0, r);
        gen.add(demoSecSpinner, 1, r++);
        gen.add(new Label("Volume:"), 0, r);
        gen.add(volSlider, 1, r++);
        gen.add(new Label("Config Password:"), 0, r);
        gen.add(pwdCfgField, 1, r++);
        gen.add(new Label("Report Password:"), 0, r);
        gen.add(pwdRepField, 1, r);

        // Keys tab
        GridPane keys = new GridPane();
        keys.setHgap(10);
        keys.setVgap(8);
        keys.setPadding(new Insets(14));

        TextField kUp = new TextField(cfg.getKeyUp());
        TextField kDown = new TextField(cfg.getKeyDown());
        TextField kLeft = new TextField(cfg.getKeyLeft());
        TextField kRight = new TextField(cfg.getKeyRight());
        TextField kPlay = new TextField(cfg.getKeyPlay());
        TextField kCoin = new TextField(cfg.getKeyCoin());
        TextField kDel = new TextField(cfg.getKeyDelete());
        TextField kCfg = new TextField(cfg.getKeyConfig());
        TextField kRep = new TextField(cfg.getKeyReport());
        TextField kFree = new TextField(cfg.getKeyFreeCredit());

        int kr = 0;
        keys.addRow(kr++, new Label("Up:"), kUp);
        keys.addRow(kr++, new Label("Down:"), kDown);
        keys.addRow(kr++, new Label("Left / Folder:"), kLeft);
        keys.addRow(kr++, new Label("Right / Tracks:"), kRight);
        keys.addRow(kr++, new Label("Play / Enqueue:"), kPlay);
        keys.addRow(kr++, new Label("Insert Coin:"), kCoin);
        keys.addRow(kr++, new Label("Delete / Skip:"), kDel);
        keys.addRow(kr++, new Label("Open Config:"), kCfg);
        keys.addRow(kr++, new Label("Open Report:"), kRep);
        keys.addRow(kr, new Label("Free Credit Pulse:"), kFree);

        TabPane tabs = new TabPane(
                new Tab("General & Audio", gen),
                new Tab("Keyboard / Arcade Keys", keys)
        );
        tabs.getTabs().forEach(t -> t.setClosable(false));
        dialog.getDialogPane().setContent(tabs);

        dialog.setResultConverter(btn -> {
            if (btn != saveBtn) {
                return false;
            }
            cfg.setMediaPath(mediaPathField.getText().trim());
            cfg.setCreditPerCoin(creditSpinner.getValue());
            cfg.setFreePlay(freePlayCheck.isSelected());
            cfg.setFullscreen(fullscreenCheck.isSelected());
            cfg.setDemoEnabled(demoCheck.isSelected());
            cfg.setDemoIntervalSec(demoSecSpinner.getValue());
            cfg.setVolume((int) Math.round(volSlider.getValue()));
            if (!pwdCfgField.getText().isBlank()) {
                cfg.setPwdConfig(pwdCfgField.getText());
            }
            if (!pwdRepField.getText().isBlank()) {
                cfg.setPwdReport(pwdRepField.getText());
            }
            cfg.setKeyUp(kUp.getText().trim().toUpperCase());
            cfg.setKeyDown(kDown.getText().trim().toUpperCase());
            cfg.setKeyLeft(kLeft.getText().trim().toUpperCase());
            cfg.setKeyRight(kRight.getText().trim().toUpperCase());
            cfg.setKeyPlay(kPlay.getText().trim().toUpperCase());
            cfg.setKeyCoin(kCoin.getText().trim().toUpperCase());
            cfg.setKeyDelete(kDel.getText().trim().toUpperCase());
            cfg.setKeyConfig(kCfg.getText().trim().toUpperCase());
            cfg.setKeyReport(kRep.getText().trim().toUpperCase());
            cfg.setKeyFreeCredit(kFree.getText().trim().toUpperCase());

            db.saveConfig(cfg);
            return true;
        });

        return dialog.showAndWait().orElse(false);
    }
}
