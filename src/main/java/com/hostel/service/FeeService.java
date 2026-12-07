package com.hostel.service;

import com.hostel.model.Fee;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDate;

@Service
public class FeeService {
    private final JdbcTemplate jdbcTemplate;

    public FeeService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Fee> getFees() {
        return jdbcTemplate.query("""
                SELECT f.fee_id, f.student_id, s.full_name AS student_name,
                       f.room_fee, f.other_fee, f.total_fee,
                       f.payment_status, f.payment_mode, f.payment_date
                FROM fee f
                JOIN student s ON s.student_id = f.student_id
                ORDER BY f.fee_id DESC
                """, this::mapFee);
    }

    public List<Fee> getFeesForUser(Long studentId) {
        if (studentId == null) {
            return List.of();
        }

        ensureFeeRecordForStudent(studentId);

        return jdbcTemplate.query("""
                SELECT f.fee_id, f.student_id, s.full_name AS student_name,
                       f.room_fee, f.other_fee, f.total_fee,
                       f.payment_status, f.payment_mode, f.payment_date
                FROM fee f
                JOIN student s ON s.student_id = f.student_id
                WHERE f.student_id = ?
                ORDER BY f.fee_id DESC
                """, this::mapFee, studentId);
    }

    private void ensureFeeRecordForStudent(Long studentId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM fee WHERE student_id = ?",
                Long.class,
                studentId
        );

        if (count != null && count > 0) {
            return;
        }

        jdbcTemplate.update("""
                INSERT INTO fee (student_id, room_fee, other_fee, total_fee, payment_status)
                VALUES (?, 5000.00, 0.00, 5000.00, 'Pending')
                """, studentId);
    }

    public List<Fee> getFeesForUser(String username) {
        if (username == null || username.isBlank()) {
            return List.of();
        }

        return jdbcTemplate.query("""
                SELECT f.fee_id, f.student_id, s.full_name AS student_name,
                       f.room_fee, f.other_fee, f.total_fee,
                       f.payment_status, f.payment_mode, f.payment_date
                FROM fee f
                JOIN student s ON s.student_id = f.student_id
                WHERE s.username = ?
                ORDER BY f.fee_id DESC
                """, this::mapFee, username.trim());
    }

    private Fee mapFee(java.sql.ResultSet resultSet, int rowNumber) throws java.sql.SQLException {
        return new Fee(
                resultSet.getLong("fee_id"),
                resultSet.getLong("student_id"),
                resultSet.getString("student_name"),
                resultSet.getBigDecimal("room_fee"),
                resultSet.getBigDecimal("other_fee"),
                resultSet.getBigDecimal("total_fee"),
                resultSet.getString("payment_status"),
                resultSet.getString("payment_mode"),
                resultSet.getDate("payment_date") == null
                        ? null
                        : resultSet.getDate("payment_date").toLocalDate());
    }

    public boolean payFee(long feeId, Long studentId, String paymentMode) {
        if (studentId == null || paymentMode == null || paymentMode.isBlank()) {
            return false;
        }

        return jdbcTemplate.update("""
                UPDATE fee
                SET payment_status = 'Paid',
                    payment_mode = ?,
                    payment_date = ?
                WHERE fee_id = ?
                  AND student_id = ?
                  AND payment_status <> 'Paid'
                """, paymentMode.trim(), LocalDate.now(), feeId, studentId) == 1;
    }

    public boolean payFee(long feeId, String username, String paymentMode) {
        if (paymentMode == null || paymentMode.isBlank()) {
            return false;
        }

        return jdbcTemplate.update("""
                UPDATE fee f
                JOIN student s ON s.student_id = f.student_id
                SET f.payment_status = 'Paid',
                    f.payment_mode = ?,
                    f.payment_date = ?
                WHERE f.fee_id = ?
                  AND s.username = ?
                  AND f.payment_status <> 'Paid'
                """, paymentMode.trim(), LocalDate.now(), feeId, username.trim()) == 1;
    }
}
