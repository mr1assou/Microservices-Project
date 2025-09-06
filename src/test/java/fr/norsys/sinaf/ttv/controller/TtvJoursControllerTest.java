package fr.norsys.sinaf.ttv.controller;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import fr.norsys.sinaf.ttv.client.RessourceClient;
import fr.norsys.sinaf.ttv.dto.DefaultTtvDayRequest;
import fr.norsys.sinaf.ttv.dto.DefaultTtvRessourceDto;
import fr.norsys.sinaf.ttv.dto.ProjectDto;
import fr.norsys.sinaf.ttv.dto.RessourceDto;
import fr.norsys.sinaf.ttv.dto.TtvJoursColabDto;
import fr.norsys.sinaf.ttv.service.TtvJoursService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


@RunWith(SpringRunner.class)
public class TtvJoursControllerTest extends ATtvJoursTest {

    private static final String api = "/jours";
    private MockMvc mockMvc;
    private TtvJoursService ttvService;
    private TtvJoursController ttvJoursController;
    private RessourceClient ressourceClient;



    @Before
    public void setUp() {
        ttvService = mock(TtvJoursService.class);
        ressourceClient = mock(RessourceClient.class);
        ttvJoursController = new TtvJoursController(ttvService, ressourceClient);
        mockMvc = MockMvcBuilders.standaloneSetup(ttvJoursController).build();

    }

    @Test
    public void shouldReturnTeleTravailDays() throws Exception {
        TtvJoursColabDto dto = TtvJoursColabDto.builder()
                .idRessource(1L)
                .joursTeleTravail(Arrays.asList(LocalDate.of(2025, 7, 3)))
                .build();

        when(ttvService.getDtoJoursTeletravail(1L, 7, 2025))
                .thenReturn(dto);

        mockMvc.perform(get(api)
                        .param("idRessource", "1")
                        .param("mois", "7")
                        .param("annee", "2025")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idRessource").value(1))
                .andExpect(jsonPath("$.joursTeleTravail[0]").value("2025-07-03"));
    }

    @Test
    public void shouldReturnEmptyList() throws Exception {
        TtvJoursColabDto dto = TtvJoursColabDto.builder()
                .idRessource(2L)
                .joursTeleTravail(Collections.emptyList())
                .build();

        when(ttvService.getDtoJoursTeletravail(2L, 7, 2025))
                .thenReturn(dto);

        mockMvc.perform(get(api)
                        .param("idRessource", "2")
                        .param("mois", "7")
                        .param("annee", "2025")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idRessource").value(2))
                .andExpect(jsonPath("$.joursTeleTravail").isEmpty());
    }
    @Test
    public void shouldReturnAllCollaborateursTeleTravailDays() throws Exception {
        TtvJoursColabDto dto1 = TtvJoursColabDto.builder()
                .idRessource(1L)
                .joursTeleTravail(Arrays.asList(LocalDate.of(2025, 7, 1), LocalDate.of(2025, 7, 2)))
                .build();
        TtvJoursColabDto dto2 = TtvJoursColabDto.builder()
                .idRessource(2L)
                .joursTeleTravail(Collections.singletonList(LocalDate.of(2025, 7, 3)))
                .build();
        List<TtvJoursColabDto> dtos = Arrays.asList(dto1, dto2);

        when(ttvService.getAllDtosForAllCollaborateurs()).thenReturn(dtos);

        mockMvc.perform(get(api + "/collaborateurs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].idRessource").value(1))
                .andExpect(jsonPath("$[1].idRessource").value(2));
    }

    @Test
    public void shouldReturnEmptyListWhenNoCollaborateursHaveTeleTravail() throws Exception {
        when(ttvService.getAllDtosForAllCollaborateurs()).thenReturn(Collections.emptyList());

        mockMvc.perform(get(api + "/collaborateurs")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
    @Test
    public void shouldDefineDefaultTtvDaySuccessfully() throws Exception {
        DefaultTtvDayRequest request = new DefaultTtvDayRequest();
        request.setProjectId(5L);
        request.setJourParDefaut(3);

        doNothing().when(ttvService).definirJourParDefautEquipe(request);

        mockMvc.perform(post(api + "/defaut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(ttvService, times(1)).definirJourParDefautEquipe(request);
    }
    @Test
    public void shouldReturnBadRequestWhenMissingParametersForGetJours() throws Exception {
        mockMvc.perform(get(api)
                        .param("mois", "7")
                        .param("annee", "2025")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
    @Test
    public void shouldReturnBadRequestWhenMissingParametersForGetDefaultDay() throws Exception {
        mockMvc.perform(get(api + "/projet/defaut")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    public void shouldReturnEquipeByProjetId() throws Exception {
        Long idProjet = 123L;

        List<DefaultTtvRessourceDto> ressources = Arrays.asList(
                new DefaultTtvRessourceDto(1L, 2), // 2 = mercredi
                new DefaultTtvRessourceDto(2L, 4)  // 4 = vendredi
        );

        ProjectDto projetDto = new ProjectDto();
        projetDto.setProjectId(idProjet);
        projetDto.setRessources(ressources);

        when(ttvService.getRessourcesForProjet(idProjet)).thenReturn(projetDto);

        mockMvc.perform(get(api + "/equipes/{idProjet}", idProjet)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(idProjet))
                .andExpect(jsonPath("$.ressources[0].idRessource").value(1))
                .andExpect(jsonPath("$.ressources[0].joursTeleTravail").value(2))
                .andExpect(jsonPath("$.ressources[1].idRessource").value(2))
                .andExpect(jsonPath("$.ressources[1].joursTeleTravail").value(4));
    }

    @Test
    public void shouldReturnNotFoundWhenProjetNotFound() throws Exception {
        Long idProjet = 999L;

        when(ttvService.getRessourcesForProjet(idProjet)).thenReturn(null);

        mockMvc.perform(get(api + "/equipes/{idProjet}", idProjet)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void shouldReturnCollaborateursTtvByPilote() throws Exception {
        Long piloteId = 10L;
        int mois = 8;
        int annee = 2025;
        RessourceDto ressource1 = new RessourceDto();
        ressource1.setRessourceId(100L);
        RessourceDto ressource2 = new RessourceDto();
        ressource2.setRessourceId(101L);
        when(ressourceClient.getRessourcesByPilote(piloteId))
                .thenReturn(Arrays.asList(ressource1, ressource2));

        when(ttvService.getDtoJoursTeletravail(100L, mois, annee))
                .thenReturn(TtvJoursColabDto.builder()
                        .idRessource(100L)
                        .joursTeleTravail(Collections.emptyList())
                        .build());

        when(ttvService.getDtoJoursTeletravail(101L, mois, annee))
                .thenReturn(TtvJoursColabDto.builder()
                        .idRessource(101L)
                        .joursTeleTravail(Collections.singletonList(LocalDate.of(2025, 8, 5)))
                        .build());

        mockMvc.perform(get(api + "/pilote/{piloteId}", piloteId)
                        .param("mois", String.valueOf(mois))
                        .param("annee", String.valueOf(annee))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].idRessource").value(100))
                .andExpect(jsonPath("$[1].joursTeleTravail[0]").value("2025-08-05"));
    }
    @Test
    public void shouldReturnEmptyListWhenNoCollaborateursForPilote() throws Exception {
        when(ressourceClient.getRessourcesByPilote(10L)).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/jours/pilote/10")
                        .param("mois", "8")
                        .param("annee", "2025")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
    @Test
    public void shouldReturnBadRequestWhenMissingMoisOrAnnee() throws Exception {
        mockMvc.perform(get("/jours/pilote/10")
                        .param("annee", "2025")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/jours/pilote/10")
                        .param("mois", "8")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
    @Test
    public void shouldReturnEmptyTeletravailDaysForCollaborateurs() throws Exception {
        RessourceDto res1 = new RessourceDto();
        res1.setRessourceId(100L);
        RessourceDto res2 = new RessourceDto();
        res2.setRessourceId(101L);

        when(ressourceClient.getRessourcesByPilote(10L)).thenReturn(Arrays.asList(res1, res2));

        when(ttvService.getDtoJoursTeletravail(anyLong(), eq(8), eq(2025)))
                .thenReturn(TtvJoursColabDto.builder().idRessource(100L).joursTeleTravail(Collections.emptyList()).build())
                .thenReturn(TtvJoursColabDto.builder().idRessource(101L).joursTeleTravail(Collections.emptyList()).build());

        mockMvc.perform(get("/jours/pilote/10")
                        .param("mois", "8")
                        .param("annee", "2025")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].joursTeleTravail").isEmpty())
                .andExpect(jsonPath("$[1].joursTeleTravail").isEmpty());
    }

}

