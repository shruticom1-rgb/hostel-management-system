package com.hostel.controller;

import com.hostel.model.Room;
import com.hostel.model.User;
import com.hostel.service.RoomService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class RoomController {
    private final RoomService roomService;
    private final boolean databaseEnabled;

    public RoomController(RoomService roomService,
                          @Value("${app.database.enabled:false}") boolean databaseEnabled) {
        this.roomService = roomService;
        this.databaseEnabled = databaseEnabled;
    }

    @GetMapping("/rooms")
    public String rooms(HttpSession session, Model model) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }

        model.addAttribute("rooms", databaseEnabled ? roomService.getRooms() : List.of());
        return "rooms";
    }

    @PostMapping("/rooms/{roomNumber}/book")
    public String bookRoom(@PathVariable String roomNumber,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        if (user.getUsername() != null && roomService.bookRoom(roomNumber, user.getUsername())) {
            redirectAttributes.addFlashAttribute("success", "Room " + roomNumber + " booked successfully.");
            return "redirect:/fees";
        } else {
            redirectAttributes.addFlashAttribute("error", "That room is no longer available.");
        }
        return "redirect:/rooms";
    }
}
