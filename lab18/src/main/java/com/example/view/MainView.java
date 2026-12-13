package com.example.view;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

import com.example.model.ImportReport;
import com.example.viewmodel.MainViewModel;
import com.google.gson.JsonParseException;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;

public class MainView {

    @FXML
    private ListView<String> userListView;
    @FXML
    private TextField nameField;
    @FXML
    private TextField emailField;

    private MainViewModel viewModel;

    public void setViewModel(MainViewModel viewModel) {
        this.viewModel = viewModel;
        updateUserList(); // Загрузка данных при старте
    }

    @FXML
    private void onImportClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите JSON-файл для импорта");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));

        File file = fileChooser.showOpenDialog(userListView.getScene().getWindow());
        if (file == null) {
            return; // диалог отменён: ничего не импортируем и ничего не показываем
        }
        try {
            ImportReport report = viewModel.importUsersFromJson(file.getAbsolutePath());
            updateUserList();
            showInfo("Импорт завершён", report.toText());
        } catch (JsonParseException e) {
            showError("Ошибка импорта", "Файл не является корректным JSON-массивом записей. "
                    + "Ничего не импортировано.\n" + e.getMessage());
        } catch (IOException e) {
            showError("Ошибка импорта", "Не удалось прочитать файл: " + e.getMessage());
        } catch (SQLException e) {
            updateUserList();
            showError("Ошибка базы данных", "Запись в базу не удалась, изменения отменены: " + e.getMessage());
        }
    }

    @FXML
    private void onAddClicked() {
        try {
            ImportReport report = viewModel.addUser(nameField.getText(), emailField.getText());
            if (report.getAdded() == 1) {
                nameField.clear();
                emailField.clear();
                updateUserList();
            } else {
                showError("Запись не добавлена", String.join("\n", report.getRejectedReasons()));
            }
        } catch (SQLException e) {
            showError("Ошибка базы данных", "Запись в базу не удалась: " + e.getMessage());
        }
    }

    @FXML
    private void onExportClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Экспорт в JSON");
        fileChooser.setInitialFileName("export.json");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));

        File file = fileChooser.showSaveDialog(userListView.getScene().getWindow());
        if (file == null) {
            return;
        }
        if (file.exists()) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Файл «" + file.getName() + "» уже существует. Заменить его?",
                    ButtonType.OK, ButtonType.CANCEL);
            confirm.setTitle("Подтверждение замены");
            confirm.setHeaderText(null);
            Optional<ButtonType> answer = confirm.showAndWait();
            if (answer.isEmpty() || answer.get() != ButtonType.OK) {
                return;
            }
        }
        try {
            viewModel.exportUsersToJson(file);
            showInfo("Экспорт выполнен", "Данные сохранены в " + file.getAbsolutePath());
        } catch (IOException | SQLException e) {
            showError("Ошибка экспорта", "Не удалось сохранить файл: " + e.getMessage());
        }
    }

    private void updateUserList() {
        try {
            userListView.getItems().clear();
            viewModel.getAllUsers().forEach(user -> userListView.getItems().add(
                    String.format("%s (%s)", user.getName(), user.getEmail())));
        } catch (Exception e) {
            showError("Ошибка загрузки пользователей", "Не удалось загрузить список пользователей: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
