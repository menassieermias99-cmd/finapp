package com.example.finapp.controller;

import com.example.finapp.model.Transaction;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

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

        // Bind TableView columns to Transaction record fields
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colAmount.setCellValueFactory(new PropertyValueFactory("amount"));

        transactionTable.setItems(transactions);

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
        System.out.println("Add transaction button clicked.");
    }
}
