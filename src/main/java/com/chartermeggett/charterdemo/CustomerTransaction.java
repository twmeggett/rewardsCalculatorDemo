package com.chartermeggett.charterdemo;

import java.time.LocalDate;

public record CustomerTransaction(LocalDate date, String description, double amount) {}
