package com.example.finapp.model;

import java.time.LocalDate;

public record Transaction (
        LocalDate date,
        String description,
        String category,
        String type,
        double amount
) {}