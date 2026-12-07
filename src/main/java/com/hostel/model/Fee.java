package com.hostel.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Fee(
        long feeId,
        long studentId,
        String studentName,
        BigDecimal roomFee,
        BigDecimal otherFee,
        BigDecimal totalFee,
        String paymentStatus,
        String paymentMode,
        LocalDate paymentDate) {
}
