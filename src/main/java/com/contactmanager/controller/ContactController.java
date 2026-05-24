package com.contactmanager.controller;

import com.contactmanager.model.Contact;
import com.contactmanager.dao.ContactDao;
import com.contactmanager.dao.JdbcContactDao;
import com.contactmanager.service.ContactService;

import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class ContactController {

    private static final Logger logger = Logger.getLogger(ContactController.class.getName());
    private final ContactService contactService;

    @FXML private TableView<Contact> tableView;
    @FXML private TableColumn<Contact, Integer> idColumn;
    @FXML private TableColumn<Contact, String> nameColumn;
    @FXML private TableColumn<Contact, String> phoneColumn;
    @FXML private TableColumn<Contact, String> emailColumn;

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;

    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    @FXML private Label statusLabel;

    @FXML private ComboBox<String> fieldComboBox;
    @FXML private TextField filterField;

    @FXML private ProgressBar progressBar;

    private int selectedContactId = -1;

    private final Map<String, String> fieldMap = Map.of(
            "Ім'я", "name",
            "Телефон", "phone",
            "Email", "email"
    );

    public ContactController() {
        ContactDao dao = new JdbcContactDao();
        this.contactService = new ContactService(dao);
    }

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));

        fieldComboBox.getItems().addAll("Ім'я", "Телефон", "Email");

        tableView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        selectedContactId = newValue.getId();
                        nameField.setText(newValue.getName());
                        phoneField.setText(newValue.getPhone());
                        emailField.setText(newValue.getEmail());
                        updateButton.setDisable(false);
                        deleteButton.setDisable(false);
                        setStatus("Вибрано контакт: " + newValue.getName());
                    }
                }
        );

        loadAllData();
    }

    @FXML
    private void handleAdd() {
        logger.info("Додавання нового контакту");
        try {
            contactService.addContact(
                    nameField.getText(),
                    phoneField.getText(),
                    emailField.getText()
            );
            loadAllData();
            handleClear();
            setStatus("Контакт успішно додано.");
            logger.info("Контакт додано успішно");
        } catch (IllegalArgumentException ex) {
            logger.warning("Помилка додавання: " + ex.getMessage());
            showError(ex.getMessage());
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedContactId == -1) {
            showError("Виберіть контакт для редагування!");
            return;
        }
        logger.info("Оновлення контакту ID=" + selectedContactId);
        try {
            contactService.updateContact(
                    selectedContactId,
                    nameField.getText(),
                    phoneField.getText(),
                    emailField.getText()
            );
            loadAllData();
            handleClear();
            setStatus("Контакт успішно оновлено.");
            logger.info("Контакт ID=" + selectedContactId + " оновлено");
        } catch (IllegalArgumentException ex) {
            logger.warning("Помилка оновлення: " + ex.getMessage());
            showError(ex.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedContactId == -1) {
            showError("Виберіть контакт для видалення!");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Підтвердження видалення");
        alert.setHeaderText("Видалити контакт?");
        alert.setContentText("Цю дію неможливо скасувати.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                logger.info("Видалення контакту ID=" + selectedContactId);
                contactService.deleteContact(selectedContactId);
                loadAllData();
                handleClear();
                setStatus("Контакт видалено.");
                logger.info("Контакт видалено");
            }
        });
    }

    @FXML
    private void handleClear() {
        nameField.clear();
        phoneField.clear();
        emailField.clear();
        selectedContactId = -1;
        tableView.getSelectionModel().clearSelection();
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        setStatus("Готово");
    }

    @FXML
    private void handleFilterExact() {
        String selectedField = fieldComboBox.getValue();
        String value = filterField.getText();
        if (selectedField == null || value.isEmpty()) return;

        String dbField = fieldMap.get(selectedField);
        tableView.setItems(
                FXCollections.observableArrayList(
                        contactService.filterExact(dbField, value)
                )
        );
        setStatus("Фільтр: " + selectedField + " = \"" + value + "\"");
    }

    @FXML
    private void handleFilterLike() {
        String selectedField = fieldComboBox.getValue();
        String value = filterField.getText();
        if (selectedField == null || value.isEmpty()) return;

        String dbField = fieldMap.get(selectedField);
        tableView.setItems(
                FXCollections.observableArrayList(
                        contactService.filterLike(dbField, value)
                )
        );
        setStatus("Пошук: " + selectedField + " містить \"" + value + "\"");
    }

    @FXML
    private void handleReset() {
        filterField.clear();
        fieldComboBox.getSelectionModel().clearSelection();
        loadAllData();
        setStatus("Фільтр скинуто.");
    }

    private Task<List<Contact>> createValidationTask() {
        return new Task<>() {
            @Override
            protected List<Contact> call() throws Exception {
                logger.info("Початок перевірки контактів");
                List<Contact> contacts = contactService.getAllContacts();
                int total = contacts.size();

                for (int i = 0; i < total; i++) {
                    Contact c = contacts.get(i);

                    if (c.getName() == null || c.getName().isEmpty()) {
                        logger.warning("Порожнє ім'я: ID=" + c.getId());
                    }

                    if (c.getPhone() == null || !c.getPhone().matches("\\d+")) {
                        logger.warning("Некоректний телефон: ID=" + c.getId());
                    }

                    if (c.getEmail() == null || !c.getEmail().contains("@")) {
                        logger.warning("Некоректний email: ID=" + c.getId());
                    }

                    Thread.sleep(50);
                    updateProgress(i + 1, total);
                    updateMessage("Перевірено " + (i + 1) + " із " + total);
                }

                logger.info("Перевірка контактів завершена");
                return contacts;
            }
        };
    }

    @FXML
    private void handleValidateContacts() {
        logger.info("Користувач запустив перевірку контактів");

        Task<List<Contact>> task = createValidationTask();

        progressBar.progressProperty().bind(task.progressProperty());
        statusLabel.textProperty().bind(task.messageProperty());

        task.setOnSucceeded(event -> {
            List<Contact> contacts = task.getValue();
            tableView.setItems(FXCollections.observableArrayList(contacts));
            statusLabel.textProperty().unbind();
            statusLabel.setText("Перевірка завершена");
            logger.info("Перевірка виконана успішно");
        });

        task.setOnFailed(event -> {
            statusLabel.textProperty().unbind();
            statusLabel.setText("Помилка виконання");
            logger.severe("Помилка під час перевірки контактів");
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadAllData() {
        tableView.setItems(
                FXCollections.observableArrayList(
                        contactService.getAllContacts()
                )
        );
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Помилка введення");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        setStatus("Помилка: " + message);
    }
}
