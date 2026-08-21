package com.example.finapp.controller;

import com.example.finapp.model.Transaction;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardController {

    @FXML private Label totalIncomeLabel;
    @FXML private Label totalExpenseLabel;
    @FXML private Label netBalanceLabel;

    @FXML private PieChart expensePieChart;
    @FXML private TableView<Transaction> transactionTable;
    @FXML private TableColumn<Transaction, LocalDate> colDate;
    @FXML private TableColumn<Transaction, String> colDescription;
    @FXML private TableColumn<Transaction, String> colCategory;
    @FXML private TableColumn<Transaction, Double> colAmount;
    @FXML private TableColumn<Transaction, Void> colAction;

    @FXML private TextField descriptionInput;
    @FXML private TextField amountInput;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private DatePicker datePicker;

    private final ObservableList<Transaction> transactions = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        //UI Stub initializing options
        typeComboBox.getItems().addAll("Expense", "Income");
        typeComboBox.setValue("Expense");

        categoryComboBox.getItems().addAll("Food", "Rent", "Utilities", "Salary", "Entertainment");
        categoryComboBox.setValue("Food");

        datePicker.setValue(LocalDate.now());

        // Replace Property value factory with type-safe record accessor lambdas
        colDate.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().date()));
        colDescription.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().description()));
        colCategory.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().category()));
        colAmount.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().amount()));

        transactionTable.setItems(transactions);

        // Format Amount Column with Currency + Color (+  $3,500.00 / -$145.50)

        colAmount.setCellFactory(column -> new TableCell<Transaction, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);

                if(empty || amount == null) {
                    setText(null);
                    setStyle("");
                } else {
                    // Access the current row's transaction
                    Transaction item = getTableView().getItems().get(getIndex());
                    boolean isIncome = "Income".equalsIgnoreCase(item.type());

                    if (isIncome) {
                        setText(String.format("+$%.2f", amount));
                        setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold; -fx-alignment: CENTER-RIGHT;");
                    } else {
                        setText(String.format("-$%.2f", amount));
                        setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold; -fx-alignment: CENTER-RIGHT;");
                    }
                }
            }
        });

        colCategory.setCellFactory(column -> new TableCell<Transaction, String>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(String category, boolean empty) {
                super.updateItem(category, empty);

                if (empty || category == null) {
                    setGraphic(null);
                } else {
                    badge.setText(category);

                    String bgColor = "#f1f5f9";
                    String textColor = "#475569";

                    switch (category.toLowerCase()){
                        case "salary" -> { bgColor = "#d1fae5"; textColor = "#065f46"; }
                        case "food" -> { bgColor = "#fef3c7"; textColor = "#92400e"; }
                        case "rent" -> { bgColor = "#fee2e2"; textColor = "#991b1b"; }
                        case "utilities" -> { bgColor = "#e0f2fe"; textColor = "#075985"; }
                    }

                    badge.setStyle(String.format(
                            "-fx-padding: 3px 10px; -fx-background-radius: 12px; -fx-font-weight: bold; -fx-background-color: %s; -fx-text-fill: %s;", bgColor, textColor
                    ));

                    setGraphic(badge);
                }
            }
        });

        colAction.setCellFactory(column -> new TableCell<Transaction, Void>() {
           private final Button deleteButton = new Button("✕");

            {
                // Styling the delete button =
                deleteButton.setStyle(
                        """
                       -fx-background-color: #fee2e2;
                       -fx-text-fill: #ef4444;
                       -fx-font-weight: bold;
                       -fx-border-color: #fca5a5;
                       -fx-border-radius: 4px;
                       -fx-background-radius: 4px;
                       -fx-padding: 2px 8px;
                       -fx-cursor: hand;
                        """
                );

                deleteButton.setOnAction(
                        event -> {
                            Transaction transaction = getTableView().getItems().get(getIndex());
                            transactions.remove(transaction);
                            updateDashboard();
                        });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteButton);
                }
            }
        });

        // Load mock dataset and refresh dashboard stats
        loadMockData();
        updateDashboard();
    }

    private void loadMockData() {
        transactions.setAll(
                new Transaction(LocalDate.now().minusDays(1), "Monthly Salary", "Salary", "Income", 3500.00),
                new Transaction(LocalDate.now().minusDays(2), "Grocery Shopping", "Food", "Expense", 145.50),
                new Transaction(LocalDate.now().minusDays(3), "Apartment Rent", "Rent", "Expense", 1200.00),
                new Transaction(LocalDate.now().minusDays(4), "Electricity Bill", "Utilities", "Expense", 85.20),
                new Transaction(LocalDate.now().minusDays(5), "Movie Night", "Entertainment", "Expense", 35.00),
                new Transaction(LocalDate.now().minusDays(6), "Restaurant Dinner", "Food", "Expense", 62.80)
        );
    }

    private void updateDashboard() {
        double totalIncome = transactions.stream()
                .filter(t -> "Income".equalsIgnoreCase(t.type()))
                .mapToDouble(Transaction::amount)
                .sum();

        double totalExpense = transactions.stream()
                .filter(t -> "Expense".equalsIgnoreCase(t.type()))
                .mapToDouble(Transaction::amount)
                .sum();

        double netBalance = totalIncome - totalExpense;

        totalIncomeLabel.setText(String.format("$%.2f", totalIncome));
        totalExpenseLabel.setText(String.format("$%.2f", totalExpense));
        netBalanceLabel.setText(String.format("$%.2f", netBalance));

        //Group expenses by category for the PieChart
        if (expensePieChart != null) {
            ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
            Map<String, Double> expenseByCategory = transactions.stream()
                    .filter(t -> "Expense".equalsIgnoreCase(t.type()))
                    .collect(Collectors.groupingBy(Transaction::category, Collectors.summingDouble(Transaction::amount)));

            expenseByCategory.forEach((category, sum) -> pieData.add(new PieChart.Data(category, sum)));
            expensePieChart.setData(pieData);
        }
    }

    @FXML
    private void handleAddTransaction() {
        String description = descriptionInput.getText() == null ? "" : descriptionInput.getText().trim();
        String amountText = amountInput.getText() == null ? "" : amountInput.getText().trim();
        String type = typeComboBox.getValue();
        String category = categoryComboBox.getValue();
        LocalDate date = datePicker.getValue();

        // Validate my description
        if (description.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter a description.");
            return;
        }

        //Validate numeric amount
        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                showAlert(Alert.AlertType.WARNING, "Validation Error", "Amount must be greater than 0.");
                return;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please enter a valid numeric amount (e.g. 45.50).");
            return;
        }

        // Validate dropdowns & date
        if (type == null || category == null || date == null) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please select a type, category, and date.");
        }

        // Create and prepend new transactions
        Transaction newTransaction = new Transaction(date, description, category, type, amount);
        transactions.add(0, newTransaction);

        //Refresh dashboard stats and clear form inputs
        updateDashboard();

        descriptionInput.clear();
        amountInput.clear();
        datePicker.setValue(LocalDate.now());
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
