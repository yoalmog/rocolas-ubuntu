package com.rockola.ui;

import com.rockola.db.DatabaseManager;
import com.rockola.model.ReportEntry;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.List;

/**
 * Commercial coin and credit report dialog with archive-and-clear support.
 */
public final class ReportDialog {
    private ReportDialog() {}

    public static void show(Window owner, DatabaseManager db) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle("Reporte de Monedas y Créditos");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        TableView<ReportEntry> table = new TableView<>();
        table.setPrefSize(460, 300);

        TableColumn<ReportEntry, String> colDay = new TableColumn<>("Fecha / Day");
        colDay.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().day()));
        colDay.setPrefWidth(160);

        TableColumn<ReportEntry, Number> colCoins = new TableColumn<>("Monedas / Coins");
        colCoins.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().coins()));
        colCoins.setPrefWidth(140);

        TableColumn<ReportEntry, Number> colCredits = new TableColumn<>("Créditos / Credits");
        colCredits.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().credits()));
        colCredits.setPrefWidth(140);

        table.getColumns().addAll(colDay, colCoins, colCredits);

        Label totalsLabel = new Label();
        Runnable reload = () -> {
            List<ReportEntry> rows = db.getReports();
            table.setItems(FXCollections.observableArrayList(rows));
            int coins = rows.stream().mapToInt(ReportEntry::coins).sum();
            int credits = rows.stream().mapToInt(ReportEntry::credits).sum();
            totalsLabel.setText("Total Monedas: " + coins + "   |   Total Créditos: " + credits);
        };
        reload.run();

        Button clearBtn = new Button("Limpiar y Archivar (Clear & Archive)");
        clearBtn.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Archive current report to historial and reset daily counters?",
                    ButtonType.YES, ButtonType.NO);
            confirm.initOwner(owner);
            if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                db.clearAndArchiveReports();
                reload.run();
            }
        });

        VBox content = new VBox(10, table, new HBox(12, totalsLabel, clearBtn));
        content.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }
}
