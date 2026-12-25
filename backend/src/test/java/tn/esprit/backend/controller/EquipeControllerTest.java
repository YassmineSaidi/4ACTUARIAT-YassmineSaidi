package tn.esprit.backend.controller;

import java.util.List;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import static org.mockito.Mockito.*;
import tn.esprit.backend.service.IEquipeService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EquipeControllerTest {
    private final IEquipeService service = mock(IEquipeService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new EquipeController(service)).build();
    private final Equipe item = new Equipe();

    @Test
    void creation() throws Exception {
        item.setId(7L);
        when(service.addEquipe(argThat(x -> "CI".equals(x.getNom())))).thenReturn(item);
        mvc.perform(post("/equipe/add").contentType("application/json").content("{\"nom\":\"CI\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void modification() throws Exception {
        item.setNom("CD");
        when(service.updateEquipe(argThat(x -> Long.valueOf(7).equals(x.getId()) && "CD".equals(x.getNom())))).thenReturn(item);
        mvc.perform(put("/equipe/update").contentType("application/json").content("{\"id\":7,\"nom\":\"CD\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("CD"));
    }

    @Test
    void suppression() throws Exception {
        mvc.perform(delete("/equipe/delete/7")).andExpect(status().isOk());
        verify(service).deleteEquipe(7L);
    }

    @Test
    void lecture() throws Exception {
        item.setId(7L);
        when(service.getEquipeById(7L)).thenReturn(item);
        mvc.perform(get("/equipe/get/7")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void listeVide() throws Exception {
        when(service.getAllEquipes()).thenReturn(List.of());
        mvc.perform(get("/equipe/all")).andExpect(status().isOk()).andExpect(content().string("[]"));
        verify(service).getAllEquipes();
    }

    @Test
    void identifiantInvalide() throws Exception {
        mvc.perform(get("/equipe/get/abc")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void filtre() throws Exception {
        item.setId(7L);
        when(service.getEquipesByEntreprise(8L)).thenReturn(List.of(item));
        mvc.perform(get("/equipe/by-entreprise/8")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(7));
    }

    @Test
    void affectationEntreprise() throws Exception {
        item.setId(7L);
        when(service.assignEquipeToEntreprise(7L, 8L)).thenReturn(item);
        mvc.perform(put("/equipe/assign-entreprise/7/8")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void affectationProjet() throws Exception {
        item.setId(7L);
        when(service.assignEquipeToProjet(7L, 8L)).thenReturn(item);
        mvc.perform(put("/equipe/assign-projet/7/8")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }
}
