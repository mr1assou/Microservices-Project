package fr.norsys.sinaf.ttv.controller;

import fr.norsys.sinaf.ttv.dto.TtvDemandeDto;
import org.junit.Test;
import org.springframework.http.MediaType;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class TtvDemandeControllerTest extends ATtvDemandeTest {

    private static final String api = "/demandes";

    @Test
    public void shouldAjouterDemandeSuccessfully() throws Exception {

        TtvDemandeDto demande = TtvDemandeDto.builder()
                .idRessource(1L)
                .dateDemande(LocalDateTime.of(2025, 8, 20, 10, 0))
                .motif("Travail à distance")
                .build();


        doNothing().when(demandeService).ajouterDemande(any(TtvDemandeDto.class));

        mockMvc.perform(post(api)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(demande)))
                .andExpect(status().isOk());

        verify(demandeService, times(1)).ajouterDemande(any(TtvDemandeDto.class));
    }

    @Test
    public void shouldReturnMesDemandes() throws Exception {
        TtvDemandeDto d1 = TtvDemandeDto.builder().idRessource(1L).motif("Urgence").build();
        when(demandeService.getDemandesByRessource(1L)).thenReturn(Collections.singletonList(d1));

        mockMvc.perform(get(api + "/mesdemandes")
                        .param("idRessource", "1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idRessource").value(1))
                .andExpect(jsonPath("$[0].motif").value("Urgence"));
    }

    @Test
    public void shouldReturnDemandesExceptionnelles() throws Exception {
        TtvDemandeDto d1 = TtvDemandeDto.builder().idRessource(2L).motif("Exceptionnelle").build();
        when(demandeService.getDemandesExceptionnelles()).thenReturn(Arrays.asList(d1));

        mockMvc.perform(get(api + "/rh")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].motif").value("Exceptionnelle"));
    }

    @Test
    public void shouldReturnDemandesReprogrammationByPilote() throws Exception {
        TtvDemandeDto d1 = TtvDemandeDto.builder().idRessource(3L).motif("Reprogrammation").build();
        when(demandeService.getDemandesReprogrammationByPilote(10L)).thenReturn(Arrays.asList(d1));

        mockMvc.perform(get(api + "/pilote/10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].motif").value("Reprogrammation"));
    }

    @Test
    public void shouldReturnEmptyListWhenNoDemandes() throws Exception {
        when(demandeService.getDemandesByRessource(99L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get(api + "/mesdemandes")
                        .param("idRessource", "99")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
