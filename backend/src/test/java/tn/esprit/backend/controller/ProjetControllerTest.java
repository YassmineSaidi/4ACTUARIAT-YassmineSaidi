package tn.esprit.backend.controller;

import java.util.List;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import static org.mockito.Mockito.*;
import tn.esprit.backend.service.IProjetService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProjetControllerTest {
    private final IProjetService service = mock(IProjetService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ProjetController(service)).build();
    private final Projet item = new Projet();

    @Test
    void creation() throws Exception {
        item.setId(7L);
        when(service.addProjet(argThat(x -> "CI".equals(x.getSujet())))).thenReturn(item);
        mvc.perform(post("/projet/add").contentType("application/json").content("{\"sujet\":\"CI\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void modification() throws Exception {
        item.setSujet("CD");
        when(service.updateProjet(argThat(x -> Long.valueOf(7).equals(x.getId()) && "CD".equals(x.getSujet())))).thenReturn(item);
        mvc.perform(put("/projet/update").contentType("application/json").content("{\"id\":7,\"sujet\":\"CD\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.sujet").value("CD"));
    }

    @Test
    void suppression() throws Exception {
        mvc.perform(delete("/projet/delete/7")).andExpect(status().isOk());
        verify(service).deleteProjet(7L);
    }

    @Test
    void lecture() throws Exception {
        item.setId(7L);
        when(service.getProjetById(7L)).thenReturn(item);
        mvc.perform(get("/projet/get/7")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void listeVide() throws Exception {
        when(service.getAllProjets()).thenReturn(List.of());
        mvc.perform(get("/projet/all")).andExpect(status().isOk()).andExpect(content().string("[]"));
        verify(service).getAllProjets();
    }

    @Test
    void identifiantInvalide() throws Exception {
        mvc.perform(get("/projet/get/abc")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}
