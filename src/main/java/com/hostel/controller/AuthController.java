package com.hostel.controller;

import com.hostel.model.User;
import com.hostel.service.HostelService;
import com.hostel.service.DashboardService;
import com.hostel.service.RoomService;
import com.hostel.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;

@Controller
public class AuthController {

    private final UserService userService;
    private final RoomService roomService;
    private final DashboardService dashboardService;
    private final HostelService hostelService;
    private final boolean databaseEnabled;

    public AuthController(UserService userService, RoomService roomService, DashboardService dashboardService,
                          HostelService hostelService,
                          @Value("${app.database.enabled:false}") boolean databaseEnabled) {
        this.userService = userService;
        this.roomService = roomService;
        this.dashboardService = dashboardService;
        this.hostelService = hostelService;
        this.databaseEnabled = databaseEnabled;
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("user", new User());
        return "login";
    }

    @GetMapping("/signup")
    public String signupPage(Model model) {
        model.addAttribute("user", new User());
        return "signup";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String username,
                              @RequestParam String password,
                              Model model,
                              HttpSession session) {
        User loggedInUser = userService.loginUser(username, password);
        if (loggedInUser != null) {
            session.setAttribute("loggedInUser", loggedInUser);
            return "redirect:/dashboard";
        }

        model.addAttribute("error", "Invalid username or password");
        model.addAttribute("user", new User());
        return "login";
    }

    @PostMapping("/signup")
    public String handleSignup(@ModelAttribute User user,
                              Model model,
                              HttpSession session,
                              org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        boolean registered = userService.registerUser(user);
        if (!registered) {
            model.addAttribute("error", "Unable to create account. Please check your details.");
            return "signup";
        }

        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "Account created successfully. Please log in.");
        return "redirect:/login";
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            user = new User();
            user.setUsername("Guest");
        }

        model.addAttribute("user", user);
        if (!databaseEnabled) {
            model.addAttribute("hostels", List.of());
            model.addAttribute("rooms", List.of());
            model.addAttribute("occupiedRooms", List.of());
            model.addAttribute("recentStudents", List.of());
            model.addAttribute("recentPayments", List.of());
            model.addAttribute("stats", new com.hostel.model.DashboardStats(
                0, 0, 0, 0, 0, BigDecimal.ZERO));
            return "dashboard";
        }

        try {
            var rooms = roomService.getRooms();
            model.addAttribute("rooms", rooms);
            model.addAttribute("hostels", hostelService.getHostels());
            model.addAttribute("occupiedRooms", rooms.stream()
                .filter(com.hostel.model.Room::isOccupied)
                .toList());
            model.addAttribute("recentStudents", dashboardService.getRecentStudents());
            model.addAttribute("recentPayments", dashboardService.getRecentPayments());
            model.addAttribute("stats", dashboardService.getStats());
        } catch (DataAccessException exception) {
            model.addAttribute("rooms", List.of());
            model.addAttribute("hostels", List.of());
            model.addAttribute("occupiedRooms", List.of());
            model.addAttribute("recentStudents", List.of());
            model.addAttribute("recentPayments", List.of());
            model.addAttribute("stats", new com.hostel.model.DashboardStats(
                0, 0, 0, 0, 0, BigDecimal.ZERO));
        }
        return "dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
