package com.hostel.service;

import com.hostel.model.DashboardStats;
import com.hostel.model.PaymentSummary;
import com.hostel.model.StudentSummary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Service
public class DashboardService {
    private final JdbcTemplate jdbcTemplate;

    public DashboardService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public DashboardStats getStats() {
        long totalStudents = count("SELECT COUNT(*) FROM student");
        long totalRooms = count("SELECT COUNT(*) FROM room");
        long occupiedRooms = count("""
                SELECT COUNT(*)
                FROM student
                WHERE room_id IS NOT NULL
                """);
        long pendingFees = count("""
                SELECT COUNT(*) FROM fee
                WHERE payment_status = 'Pending'
                """);
        BigDecimal totalCollection = jdbcTemplate.queryForObject("""
                SELECT COALESCE(SUM(total_fee), 0)
                FROM fee
                WHERE payment_status = 'Paid'
                  AND payment_date >= DATE_FORMAT(CURRENT_DATE, '%Y-%m-01')
                  AND payment_date < DATE_ADD(LAST_DAY(CURRENT_DATE), INTERVAL 1 DAY)
                """, BigDecimal.class);

        return new DashboardStats(
                totalStudents,
                totalRooms,
                occupiedRooms,
                totalRooms - occupiedRooms,
                pendingFees,
                totalCollection == null ? BigDecimal.ZERO : totalCollection);
    }

    public List<StudentSummary> getRecentStudents() {
        return jdbcTemplate.query("""
                SELECT s.student_id, s.full_name AS name, s.phone, r.room_number
                FROM student s
                LEFT JOIN room r ON r.room_id = s.room_id
                ORDER BY s.student_id DESC
                LIMIT 5
                """, this::mapStudent);
    }

    public List<PaymentSummary> getRecentPayments() {
        return jdbcTemplate.query("""
                SELECT CONCAT('RCPT', LPAD(f.fee_id, 4, '0')) AS receipt_number,
                       s.full_name AS student_name,
                       f.total_fee AS amount,
                       f.payment_date,
                       f.payment_status AS status
                FROM fee f
                JOIN student s ON s.student_id = f.student_id
                ORDER BY COALESCE(f.payment_date, CURRENT_DATE) DESC, f.fee_id DESC
                LIMIT 5
                """, this::mapPayment);
    }

    private long count(String sql) {
        Long result = jdbcTemplate.queryForObject(sql, Long.class);
        return result == null ? 0 : result;
    }

    private StudentSummary mapStudent(ResultSet resultSet, int rowNumber) throws SQLException {
        return new StudentSummary(
                "STU" + String.format("%03d", resultSet.getLong("student_id")),
                resultSet.getString("name"),
                resultSet.getString("room_number"),
                resultSet.getString("phone"));
    }

    private PaymentSummary mapPayment(ResultSet resultSet, int rowNumber) throws SQLException {
        return new PaymentSummary(
                resultSet.getString("receipt_number"),
                resultSet.getString("student_name"),
                resultSet.getBigDecimal("amount"),
                resultSet.getDate("payment_date") == null
                        ? null
                        : resultSet.getDate("payment_date").toLocalDate(),
                resultSet.getString("status"));
    }
}