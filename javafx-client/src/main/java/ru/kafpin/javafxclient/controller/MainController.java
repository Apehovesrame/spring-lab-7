package ru.kafpin.javafxclient.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import ru.kafpin.javafxclient.dao.ServicemanApiDao;
import ru.kafpin.javafxclient.models.Address;
import ru.kafpin.javafxclient.models.Rank;
import ru.kafpin.javafxclient.models.Serviceman;

import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML
    private TableView<Serviceman> tableView;
    @FXML
    private TableColumn<Serviceman, Long> colId;
    @FXML
    private TableColumn<Serviceman, String> colSurname;
    @FXML
    private TableColumn<Serviceman, String> colName;
    @FXML
    private TableColumn<Serviceman, String> colPatronymic;
    @FXML
    private TableColumn<Serviceman, String> colBirthDate;
    @FXML
    private TableColumn<Serviceman, String> colPosition;
    @FXML
    private TableColumn<Serviceman, String> colRank;
    @FXML
    private TableColumn<Serviceman, String> colAddress;

    @FXML
    private TextField tfId;
    @FXML
    private TextField tfRank;

    private final ServicemanApiDao dao = new ServicemanApiDao();
    private final ObservableList<Serviceman> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSurname.setCellValueFactory(new PropertyValueFactory<>("surname"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPatronymic.setCellValueFactory(new PropertyValueFactory<>("patronymic"));
        colBirthDate.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getBirthDate() != null ? cell.getValue().getBirthDate().toString() : ""));
        colPosition.setCellValueFactory(new PropertyValueFactory<>("position"));
        colRank.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getRank() != null ? cell.getValue().getRank().getTitle() : "—"));
        colAddress.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getAddress() != null ? cell.getValue().getAddress().toString() : "—"));

        tableView.setItems(data);
        loadAllQuietly();
    }

    @FXML
    protected void onNewClick() {
        try {
            List<Rank> ranks = dao.findAllRanks();
            List<Address> addresses = dao.findAllAddresses();
            Optional<Serviceman> result = ServicemanDialog.show(null, ranks, addresses);
            if (result.isPresent()) {
                dao.save(result.get());
                loadAll();
            }
        } catch (Exception e) {
            showError("Не удалось создать запись", e.getMessage());
        }
    }

    @FXML
    protected void onEditClick() {
        Serviceman selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Выберите строку в таблице для редактирования.");
            return;
        }
        try {
            List<Rank> ranks = dao.findAllRanks();
            List<Address> addresses = dao.findAllAddresses();
            Optional<Serviceman> result = ServicemanDialog.show(selected, ranks, addresses);
            if (result.isPresent()) {
                dao.update(result.get());
                loadAll();
            }
        } catch (Exception e) {
            showError("Не удалось обновить запись", e.getMessage());
        }
    }

    @FXML
    protected void onDeleteClick() {
        Serviceman selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showInfo("Выберите строку в таблице для удаления.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить военнослужащего " + selected.getSurname() + " " + selected.getName() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Подтверждение удаления");
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                dao.delete(selected);
                loadAll();
            } catch (Exception e) {
                showError("Не удалось удалить запись", e.getMessage());
            }
        }
    }

    @FXML
    protected void onFindByIdClick() {
        String idText = tfId.getText().trim();
        if (idText.isEmpty()) {
            showInfo("Введите ID военнослужащего.");
            return;
        }
        try {
            Long id = Long.parseLong(idText);
            Serviceman found = dao.findById(id);
            data.clear();
            if (found != null) {
                data.add(found);
            } else {
                showInfo("Военнослужащий с ID " + id + " не найден.");
            }
        } catch (NumberFormatException e) {
            showError("Некорректный ID", "ID должен быть целым числом.");
        } catch (Exception e) {
            showError("Ошибка при поиске по ID", e.getMessage());
        }
    }

    @FXML
    protected void onFindByRankClick() {
        String rankPart = tfRank.getText().trim();
        if (rankPart.isEmpty()) {
            loadAll();
            return;
        }
        try {
            data.setAll(dao.findByRank(rankPart));
        } catch (Exception e) {
            showError("Ошибка при поиске по званию", e.getMessage());
        }
    }

    @FXML
    protected void onClearClick() {
        tfId.clear();
        tfRank.clear();
        loadAll();
    }

    private void loadAll() {
        try {
            data.setAll(dao.findAll());
        } catch (Exception e) {
            showError("Ошибка подключения к серверу API",
                    "Убедитесь, что Spring Boot сервер запущен на http://127.0.0.1:8080.\n\nДетали: " + e.getMessage());
        }
    }

    private void loadAllQuietly() {
        try {
            data.setAll(dao.findAll());
        } catch (Exception ignored) {
            // При запуске до старта сервера оставляем таблицу пустой с подсказкой
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle("Ошибка");
        alert.setHeaderText(title);
        alert.showAndWait();
    }
}
