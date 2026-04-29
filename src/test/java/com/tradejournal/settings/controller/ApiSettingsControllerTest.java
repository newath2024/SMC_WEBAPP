package com.tradejournal.settings.controller;

import com.tradejournal.auth.domain.User;
import com.tradejournal.auth.service.UserService;
import com.tradejournal.mistake.domain.MistakeTag;
import com.tradejournal.mistake.service.MistakeTagService;
import com.tradejournal.settings.service.SettingsService;
import com.tradejournal.setup.domain.Setup;
import com.tradejournal.setup.service.SetupService;
import com.tradejournal.shared.security.JwtAuthFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ApiSettingsControllerTest {

    private SetupService setupService;
    private MistakeTagService mistakeTagService;
    private MockMvc mockMvc;
    private User currentUser;

    @BeforeEach
    void setUp() {
        UserService userService = mock(UserService.class);
        SettingsService settingsService = mock(SettingsService.class);
        setupService = mock(SetupService.class);
        mistakeTagService = mock(MistakeTagService.class);

        ApiSettingsController controller = new ApiSettingsController(
                userService,
                settingsService,
                setupService,
                mistakeTagService
        );
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        currentUser = new User();
        currentUser.setId("settings-api-user-1");
        currentUser.setUsername("api-user");
        currentUser.setEmail("api-user@example.com");
    }

    @Test
    void updateSetupUsesCurrentUserOwnershipAndReturnsUpdatedSetup() throws Exception {
        Setup updated = new Setup();
        updated.setId("setup-1");
        updated.setName("London Sweep");
        updated.setDescription("Updated playbook");
        updated.setActive(false);

        when(setupService.updateForUser(
                eq("setup-1"),
                eq(currentUser.getId()),
                eq("London Sweep"),
                eq("Updated playbook"),
                eq(false)
        )).thenReturn(updated);

        mockMvc.perform(put("/api/settings/setups/setup-1")
                        .requestAttr(JwtAuthFilter.USER_ATTRIBUTE, currentUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "London Sweep",
                                  "description": "Updated playbook",
                                  "active": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("setup-1"))
                .andExpect(jsonPath("$.name").value("London Sweep"))
                .andExpect(jsonPath("$.description").value("Updated playbook"))
                .andExpect(jsonPath("$.active").value(false));

        verify(setupService).updateForUser(
                "setup-1",
                currentUser.getId(),
                "London Sweep",
                "Updated playbook",
                false
        );
    }

    @Test
    void updateMistakeUsesCurrentUserOwnershipAndReturnsUpdatedMistake() throws Exception {
        MistakeTag updated = new MistakeTag();
        updated.setId("mistake-1");
        updated.setName("Early Exit");
        updated.setDescription("Closed before target without plan");
        updated.setActive(false);

        when(mistakeTagService.updateForUser(
                eq("mistake-1"),
                eq(null),
                eq("Early Exit"),
                eq("Closed before target without plan"),
                eq(false),
                eq(currentUser.getId())
        )).thenReturn(updated);

        mockMvc.perform(put("/api/settings/mistakes/mistake-1")
                        .requestAttr(JwtAuthFilter.USER_ATTRIBUTE, currentUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Early Exit",
                                  "description": "Closed before target without plan",
                                  "active": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("mistake-1"))
                .andExpect(jsonPath("$.name").value("Early Exit"))
                .andExpect(jsonPath("$.description").value("Closed before target without plan"))
                .andExpect(jsonPath("$.active").value(false));

        verify(mistakeTagService).updateForUser(
                "mistake-1",
                null,
                "Early Exit",
                "Closed before target without plan",
                false,
                currentUser.getId()
        );
    }
}
