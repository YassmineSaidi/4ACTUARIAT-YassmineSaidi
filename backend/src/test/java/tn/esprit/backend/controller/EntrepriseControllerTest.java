package tn.esprit.backend.controller;

import java.util.List;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import static org.mockito.Mockito.*;
import tn.esprit.backend.service.IEntrepriseService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EntrepriseControllerTest {
    private final IEntrepriseService service = mock(IEntrepriseService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new EntrepriseController(service)).build();
    private final Entreprise item = new Entreprise();

    @Test
    void creation() throws Exception {
        item.setId(7L);
        when(service.addEntreprise(argThat(x -> "CI".equals(x.getNom())))).thenReturn(item);
        mvc.perform(post("/entreprise/add").contentType("application/json").content("{\"nom\":\"CI\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void modification() throws Exception {
        item.setNom("CD");
        when(service.updateEntreprise(argThat(x -> Long.valueOf(7).equals(x.getId()) && "CD".equals(x.getNom())))).thenReturn(item);
        mvc.perform(put("/entreprise/update").contentType("application/json").content("{\"id\":7,\"nom\":\"CD\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("CD"));
    }

    @Test
    void suppression() throws Exception {
        mvc.perform(delete("/entreprise/delete/7")).andExpect(status().isOk());
        verify(service).deleteEntreprise(7L);
    }

    @Test
    void lecture() throws Exception {
        item.setId(7L);
        when(service.getEntrepriseById(7L)).thenReturn(item);
        mvc.perform(get("/entreprise/get/7")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void listeVide() throws Exception {
        when(service.getAllEntreprises()).thenReturn(List.of());
        mvc.perform(get("/entreprise/all")).andExpect(status().isOk()).andExpect(content().string("[]"));
        verify(service).getAllEntreprises();
    }

    @Test
    void identifiantInvalide() throws Exception {
        mvc.perform(get("/entreprise/get/abc")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
