package com.hostel.service;

import com.hostel.model.Hostel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HostelService {
    private final JdbcTemplate jdbcTemplate;

    public HostelService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Hostel> getHostels() {
        return jdbcTemplate.query("""
                  SELECT h.hostel_id, h.hostel_name, h.hostel_type,
                      COALESCE((SELECT COUNT(*) FROM room r WHERE r.hostel_id = h.hostel_id), 0) AS total_rooms,
                      h.address
                FROM hostel h
                ORDER BY h.hostel_id
                """, (resultSet, rowNumber) -> new Hostel(
                resultSet.getLong("hostel_id"),
                resultSet.getString("hostel_name"),
                resultSet.getString("hostel_type"),
                ((Number) resultSet.getObject("total_rooms")).intValue(),
                resultSet.getString("address")));
    }
}
