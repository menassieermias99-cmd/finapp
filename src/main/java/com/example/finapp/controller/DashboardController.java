package com.example.finapp.controller;

import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;

public class DashboardController {

    @FXML private Label totalIncomeLabel;
    @FXML private Label totalExpenseLabel;
    @FXML private Label netBalanceLabel;

    @FXML private PieChart expensePieChart;
    @FXML private TableView<?> transactionTable;
    @FXML private TableColumn<?, ?> colDate;
    @FXML private TableColumn<?, ?> colDescription;
    @FXML private TableColumn<?, ?> colCategory;
    @FXML private TableColumn<?, ?> colAmount;

    @FXML private TextField descriptionInput;
    @FXML private TextField amountInput;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private ComboBox<String> categoryComboBox;
    @FXML private DatePicker datePicker;

    @FXML
    public void initialize() {
        //UI Stub initializing options
        typeComboBox.getItems().addAll("Expense", "Income");
        typeComboBox.setValue("Expense");

        categoryComboBox.getItems().addAll("Food", "Rent", "Utilities", "Salary", "Entertainment");
        categoryComboBox.setValue("Food");
    }

    @FXML
    private void handleAddTransaction() {
        System.out.println("Add transaction button clicked.");
    }
}
