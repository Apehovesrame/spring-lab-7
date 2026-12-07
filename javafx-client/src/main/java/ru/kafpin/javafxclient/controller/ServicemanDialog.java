package ru.kafpin.javafxclient.controller;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import ru.kafpin.javafxclient.models.Address;
import ru.kafpin.javafxclient.models.Rank;
import ru.kafpin.javafxclient.models.Serviceman;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Диалоговое окно для создания и редактирования данных военнослужащего.
 */
public class ServicemanDialog {

    public static Optional<Serviceman> show(Serviceman existing, List<Rank> ranks, List<Address> addresses) {
        Dialog<Serviceman> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Новый военнослужащий" : "Редактирование военнослужащего");
        dialog.setHeaderText(existing == null ? "Заполните данные нового военнослужащего" : "Измените данные (ID: " + existing.getId() + ")");

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 20));

        TextField tfSurname = new TextField();
        TextField tfName = new TextField();
        TextField tfPatronymic = new TextField();
        TextField tfNationality = new TextField();
        DatePicker dpBirthDate = new DatePicker();
        TextField tfPosition = new TextField();
        ComboBox<Rank> cbRank = new ComboBox<>(FXCollections.observableArrayList(ranks));
        ComboBox<Address> cbAddress = new ComboBox<>(FXCollections.observableArrayList(addresses));
        cbRank.setMaxWidth(Double.MAX_VALUE);
        cbAddress.setMaxWidth(Double.MAX_VALUE);

        if (existing != null) {
            tfSurname.setText(existing.getSurname());
            tfName.setText(existing.getName());
            tfPatronymic.setText(existing.getPatronymic());
            tfNationality.setText(existing.getNationality());
            dpBirthDate.setValue(existing.getBirthDate());
            tfPosition.setText(existing.getPosition());
            if (existing.getRank() != null) {
                ranks.stream()
                        .filter(r -> r.getId().equals(existing.getRank().getId()))
                        .findFirst()
                        .ifPresent(cbRank::setValue);
            }
            if (existing.getAddress() != null) {
                addresses.stream()
                        .filter(a -> a.getId().equals(existing.getAddress().getId()))
                        .findFirst()
                        .ifPresent(cbAddress::setValue);
            }
        } else {
            dpBirthDate.setValue(LocalDate.of(1995, 1, 1));
            if (!ranks.isEmpty()) cbRank.setValue(ranks.get(0));
            if (!addresses.isEmpty()) cbAddress.setValue(addresses.get(0));
        }

        grid.add(new Label("Фамилия:*"), 0, 0);
        grid.add(tfSurname, 1, 0);
        grid.add(new Label("Имя:*"), 0, 1);
        grid.add(tfName, 1, 1);
        grid.add(new Label("Отчество:"), 0, 2);
        grid.add(tfPatronymic, 1, 2);
        grid.add(new Label("Национальность:"), 0, 3);
        grid.add(tfNationality, 1, 3);
        grid.add(new Label("Дата рождения:*"), 0, 4);
        grid.add(dpBirthDate, 1, 4);
        grid.add(new Label("Должность:*"), 0, 5);
        grid.add(tfPosition, 1, 5);
        grid.add(new Label("Звание:*"), 0, 6);
        grid.add(cbRank, 1, 6);
        grid.add(new Label("Адрес:*"), 0, 7);
        grid.add(cbAddress, 1, 7);

        dialog.getDialogPane().setContent(grid);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveBtn.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (tfSurname.getText().isBlank() || tfName.getText().isBlank()
                    || tfPosition.getText().isBlank() || dpBirthDate.getValue() == null
                    || cbRank.getValue() == null || cbAddress.getValue() == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Пожалуйста, заполните все обязательные поля (*)!");
                alert.showAndWait();
                event.consume();
            }
        });

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                Serviceman result = existing != null ? existing : new Serviceman();
                result.setSurname(tfSurname.getText().trim());
                result.setName(tfName.getText().trim());
                result.setPatronymic(tfPatronymic.getText() != null ? tfPatronymic.getText().trim() : "");
                result.setNationality(tfNationality.getText() != null ? tfNationality.getText().trim() : "");
                result.setBirthDate(dpBirthDate.getValue());
                result.setPosition(tfPosition.getText().trim());
                result.setRank(cbRank.getValue());
                result.setAddress(cbAddress.getValue());
                return result;
            }
            return null;
        });

        return dialog.showAndWait();
    }
}
