package com.rockola.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.Optional;

/**
 * Simple password verification dialog for protected Config and Report screens.
 */
public final class PasswordPrompt {
    private PasswordPrompt() {}

    public static boolean verify(Window owner, String title, String expectedPassword) {
        Dialog<String> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(title);
        dialog.setHeaderText("Enter administrator password");

        ButtonType okBtn = new ButtonType("Unlock", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okBtn, ButtonType.CANCEL);

        PasswordField pwdField = new PasswordField();
        pwdField.setPromptText("Password");
        VBox box = new VBox(8, new Label("Password:"), pwdField);
        box.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(box);

        dialog.setOnShown(e -> pwdField.requestFocus());
        dialog.setResultConverter(btn -> btn == okBtn ? pwdField.getText() : null);

        Optional<String> res = dialog.showAndWait();
        if (res.isEmpty()) {
            return false;
        }
        if (res.get().equals(expectedPassword)) {
            return true;
        }
        Alert err = new Alert(Alert.AlertType.ERROR, "Incorrect password.");
        err.initOwner(owner);
        err.showAndWait();
        return false;
    }
}
