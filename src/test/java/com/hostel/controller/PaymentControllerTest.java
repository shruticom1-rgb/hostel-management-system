package com.hostel.controller;

import com.hostel.model.User;
import com.hostel.service.FeeService;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeeService feeService;

    @Test
    void feesPageRedirectsToLoginWhenUserIsNotLoggedIn() throws Exception {
        mockMvc.perform(get("/fees"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void feesPageLoadsFeeDataForLoggedInUser() throws Exception {
        User user = new User();
        user.setUserId(101L);
        user.setUsername("alice");

        MockHttpSession session = new MockHttpSession();
        session.setAttribute("loggedInUser", user);

        when(feeService.getFeesForUser(101L)).thenReturn(List.of());

        mockMvc.perform(get("/fees").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("fees"))
                .andExpect(model().attributeExists("fees"));
    }
}
