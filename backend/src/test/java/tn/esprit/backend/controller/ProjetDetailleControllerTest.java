package tn.esprit.backend.controller;

import java.util.List;
import org.junit.jupiter.api.Test;
import tn.esprit.backend.entity.*;
import static org.mockito.Mockito.*;
import tn.esprit.backend.service.IProjetDetailleService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProjetDetailleControllerTest {
    private final IProjetDetailleService service = mock(IProjetDetailleService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ProjetDetailleController(service)).build();
    private final ProjetDetaille item = new ProjetDetaille();

    @Test
    void creation() throws Exception {
        item.setId(7L);
        when(service.addProjetDetaille(argThat(x -> "CI".equals(x.getDescription())))).thenReturn(item);
        mvc.perform(post("/projet-detaille/add").contentType("application/json").content("{\"description\":\"CI\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void modification() throws Exception {
        item.setDescription("CD");
        when(service.updateProjetDetaille(argThat(x -> Long.valueOf(7).equals(x.getId()) && "CD".equals(x.getDescription())))).thenReturn(item);
        mvc.perform(put("/projet-detaille/update").contentType("application/json").content("{\"id\":7,\"description\":\"CD\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.description").value("CD"));
    }

    @Test
    void suppression() throws Exception {
        mvc.perform(delete("/projet-detaille/delete/7")).andExpect(status().isOk());
        verify(service).deleteProjetDetaille(7L);
    }

    @Test
    void lecture() throws Exception {
        item.setId(7L);
        when(service.getProjetDetailleById(7L)).thenReturn(item);
        mvc.perform(get("/projet-detaille/get/7")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void listeVide() throws Exception {
        when(service.getAllProjetsDetailles()).thenReturn(List.of());
        mvc.perform(get("/projet-detaille/all")).andExpect(status().isOk()).andExpect(content().string("[]"));
        verify(service).getAllProjetsDetailles();
    }

    @Test
    void identifiantInvalide() throws Exception {
        mvc.perform(get("/projet-detaille/get/abc")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void filtre() throws Exception {
        item.setId(7L);
        when(service.getProjetDetaillesByProjet(8L)).thenReturn(List.of(item));
        mvc.perform(get("/projet-detaille/by-projet/8")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(7));
    }

    @Test
    void affectationProjet() throws Exception {
        item.setId(7L);
        when(service.assignProjetDetailleToProjet(7L, 8L)).thenReturn(item);
        mvc.perform(put("/projet-detaille/assign-projet/7/8")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
    }
}
