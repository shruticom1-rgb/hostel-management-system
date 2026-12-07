package com.hostel.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentSummary(
        String receiptNumber,
        String studentName,
        BigDecimal amount,
        LocalDate paymentDate,
        String status) {
}