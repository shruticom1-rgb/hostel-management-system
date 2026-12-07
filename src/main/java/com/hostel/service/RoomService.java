package com.hostel.service;

import com.hostel.model.Room;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Service
public class RoomService {

    private final JdbcTemplate jdbcTemplate;

    public RoomService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Room> getRooms() {

        return jdbcTemplate.query("""
            SELECT
                r.room_id,
                r.hostel_id,
                r.room_number,
                r.room_type,
                r.capacity,
                r.occupied_beds,
                r.room_status,
                CASE
                    WHEN r.room_status = 'Full' OR r.occupied_beds >= r.capacity THEN TRUE
                    ELSE FALSE
                END AS occupied,
                GROUP_CONCAT(s.full_name ORDER BY s.full_name SEPARATOR ', ') AS booked_by
            FROM room r
            LEFT JOIN student s
                ON s.room_id = r.room_id
            GROUP BY r.room_id, r.hostel_id, r.room_number, r.room_type,
                     r.capacity, r.occupied_beds, r.room_status
            ORDER BY r.room_number
            """,
            this::mapRoom
        );
    }

    @Transactional
    public boolean bookRoom(String roomNumber, String username) {
        try {
            int updatedStudent = jdbcTemplate.update("""
                UPDATE student s
                JOIN room r ON r.room_number = ?
                SET s.room_id = r.room_id
                WHERE s.username = ?
                  AND s.room_id IS NULL
                  AND r.room_status <> 'Full'
                  AND r.occupied_beds < r.capacity
                """,
                roomNumber,
                username.trim()
            );

            if (updatedStudent != 1) {
                return false;
            }

            jdbcTemplate.update("""
                UPDATE room
                SET occupied_beds = occupied_beds + 1,
                    room_status = CASE
                        WHEN occupied_beds + 1 >= capacity THEN 'Full'
                        ELSE 'Available'
                    END
                WHERE room_number = ?
                """,
                roomNumber
            );

                        jdbcTemplate.update("""
                                INSERT INTO fee (student_id, room_fee, other_fee, total_fee, payment_status)
                                SELECT s.student_id, 5000.00, 0.00, 5000.00, 'Pending'
                                FROM student s
                                WHERE s.username = ?
                                    AND NOT EXISTS (
                                            SELECT 1 FROM fee f WHERE f.student_id = s.student_id
                                    )
                                """, username.trim());

            return true;
        } catch (Exception e) {
            System.out.println("Room booking error: " + e.getMessage());
            return false;
        }
    }

    @Transactional
    public boolean bookRoom(String roomNumber, long userId) {

        try {
            Long roomId = jdbcTemplate.query("""
                SELECT room_id
                FROM room
                WHERE room_number = ?
                  AND room_status <> 'Full'
                  AND occupied_beds < capacity
                """,
                rs -> rs.next() ? rs.getLong("room_id") : null,
                roomNumber
            );

            if (roomId == null) {
                return false;
            }

            Long existingRoom = jdbcTemplate.query("""
                SELECT room_id
                FROM student
                WHERE student_id = ?
                """,
                rs -> rs.next() ? rs.getLong("room_id") : null,
                userId
            );

            if (existingRoom != null) {
                return false;
            }

            int updatedStudent = jdbcTemplate.update("""
                UPDATE student
                SET room_id = ?
                WHERE student_id = ?
                """,
                roomId,
                userId
            );

            if (updatedStudent != 1) {
                return false;
            }

            jdbcTemplate.update("""
                UPDATE room
                SET occupied_beds = occupied_beds + 1,
                    room_status = CASE
                        WHEN occupied_beds + 1 >= capacity THEN 'Full'
                        ELSE 'Available'
                    END
                WHERE room_id = ?
                """,
                roomId
            );

            return true;

        } catch (Exception e) {
            System.out.println("Room booking error: " + e.getMessage());
            return false;
        }
    }

    private Room mapRoom(ResultSet resultSet, int rowNumber)
            throws SQLException {

        return new Room(
            resultSet.getLong("room_id"),
            resultSet.getLong("hostel_id"),
                resultSet.getString("room_number"),
                resultSet.getString("room_type"),
                resultSet.getInt("capacity"),
            resultSet.getInt("occupied_beds"),
            resultSet.getString("room_status"),
                resultSet.getBoolean("occupied"),
                resultSet.getString("booked_by")
        );
    }
}