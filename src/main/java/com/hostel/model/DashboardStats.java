package com.hostel.model;

import java.math.BigDecimal;

public record DashboardStats(
        long totalStudents,
        long totalRooms,
        long occupiedRooms,
        long availableRooms,
        long pendingFees,
        BigDecimal totalCollection) {
}