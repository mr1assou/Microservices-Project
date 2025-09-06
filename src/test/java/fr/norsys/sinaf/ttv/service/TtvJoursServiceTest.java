
package fr.norsys.sinaf.ttv.service;

import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.Mockito.*;

import fr.norsys.sinaf.ttv.client.RessourceClient;
import fr.norsys.sinaf.ttv.dto.*;

import fr.norsys.sinaf.ttv.repository.TtvJoursDao;
import fr.norsys.sinaf.ttv.service.impl.TtvJoursServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;


import java.time.LocalDate;
import java.util.*;

@RunWith(SpringJUnit4ClassRunner.class)

public class TtvJoursServiceTest {

    @Mock
    private TtvJoursDao ttvColabDao;
    @Mock
    private TtvJoursDao ttvJoursDao;
    @InjectMocks
    private TtvJoursServiceImpl ttvJoursService;
    @Mock
    private RessourceClient ressourceClient;
    @InjectMocks
    private TtvJoursServiceImpl ttvColabService;

    @Before
    public void setUp() {
        ttvColabDao = mock(TtvJoursDao.class);
        ttvColabService = new TtvJoursServiceImpl(ttvColabDao,ressourceClient);
    }

    @Test
    public void shouldReturnDtoWithJoursTeletravail() {

        Long idRessource = 1L;
        int mois = 7;
        int annee = 2025;
        List<LocalDate> expectedDates = Arrays.asList(LocalDate.of(2025, 7, 3));

        when(ttvColabDao.findJoursByRessourceAndMonthAndYear(idRessource, mois, annee))
                .thenReturn(expectedDates);


        TtvJoursColabDto result = ttvColabService.getDtoJoursTeletravail(idRessource, mois, annee);

        assertThat(result).isNotNull();
        assertThat(result.getIdRessource()).isEqualTo(idRessource);
        assertThat(result.getJoursTeleTravail()).isEqualTo(expectedDates);

        verify(ttvColabDao, times(1))
                .findJoursByRessourceAndMonthAndYear(idRessource, mois, annee);
    }

    @Test
    public void shouldReturnDtoWithEmptyListWhenNoData() {

        Long idRessource = 2L;
        int mois = 8;
        int annee = 2025;

        when(ttvColabDao.findJoursByRessourceAndMonthAndYear(idRessource, mois, annee))
                .thenReturn(Collections.emptyList());

        TtvJoursColabDto result = ttvColabService.getDtoJoursTeletravail(idRessource, mois, annee);

        assertThat(result).isNotNull();
        assertThat(result.getIdRessource()).isEqualTo(idRessource);
        assertThat(result.getJoursTeleTravail()).isEmpty();

        verify(ttvColabDao, times(1))
                .findJoursByRessourceAndMonthAndYear(idRessource, mois, annee);
    }
    @Test
    public void shouldReturnAllDtosForAllCollaborateurs() {
        Map<Long, List<LocalDate>> mockMap = new HashMap<>();
        mockMap.put(1L, Arrays.asList(LocalDate.of(2025, 7, 1)));
        mockMap.put(2L, Arrays.asList(LocalDate.of(2025, 7, 2), LocalDate.of(2025, 7, 3)));

        when(ttvColabDao.findAllDaysForAllCollaborateurs()).thenReturn(mockMap);

        List<TtvJoursColabDto> result = ttvColabService.getAllDtosForAllCollaborateurs();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getJoursTeleTravail()).isNotEmpty();
    }

    @Test
    public void shouldReturnEmptyListWhenNoDataFound() {
        when(ttvColabDao.findAllDaysForAllCollaborateurs()).thenReturn(Collections.emptyMap());

        List<TtvJoursColabDto> result = ttvColabService.getAllDtosForAllCollaborateurs();

        assertThat(result).isEmpty();
    }
    @Test
    public void shouldDefineDefaultDayForTeamWithoutException() {
        DefaultTtvDayRequest request = new DefaultTtvDayRequest();
        request.setProjectId(10L);
        request.setJourParDefaut(2);

        List<RessourceDto> collaborateurs = Arrays.asList(
                RessourceDto.builder().ressourceId(1L).build(),
                RessourceDto.builder().ressourceId(2L).build()
        );

        when(ressourceClient.getRessourcesByProjet(request.getProjectId())).thenReturn(collaborateurs);

        ttvColabService.definirJourParDefautEquipe(request);
        for (RessourceDto ressource : collaborateurs) {
            verify(ttvColabDao, times(1))
                    .ajouterOuMettreAJourTtv(ressource.getRessourceId(), request.getJourParDefaut(), request.getProjectId());
        }
        verify(ttvColabDao, times(1))
                .ajouterOuMettreAJourTtv(null,request.getJourParDefaut(), request.getProjectId());
    }

    @Test
    public void shouldReturnNullIfNoDefaultDayByProject() {
        Long projectId = 30L;

        when(ttvColabDao.findJourParDefautByProjet(projectId)).thenReturn(null);

        Integer result = ttvColabService.getJourParDefautByProjet(projectId);

        assertThat(result).isNull();
        verify(ttvColabDao, times(1)).findJourParDefautByProjet(projectId);
    }

    @Test
    public void shouldReturnEmptyListWhenInvalidMonthOrYear() {
        Long idRessource = 5L;
        int invalidMonth = 13;
        int invalidYear = -1;

        when(ttvColabDao.findJoursByRessourceAndMonthAndYear(idRessource, invalidMonth, invalidYear))
                .thenReturn(Collections.emptyList());

        TtvJoursColabDto result = ttvColabService.getDtoJoursTeletravail(idRessource, invalidMonth, invalidYear);

        assertThat(result).isNotNull();
        assertThat(result.getJoursTeleTravail()).isEmpty();
    }
    @Test
    public void shouldLogErrorWhenExceptionOccursInDefinirJourParDefautEquipe() {
        DefaultTtvDayRequest request = new DefaultTtvDayRequest();
        request.setProjectId(10L);
        request.setJourParDefaut(2);

        when(ressourceClient.getRessourcesByProjet(request.getProjectId()))
                .thenThrow(new RuntimeException("Erreur simulée"));

        ttvColabService.definirJourParDefautEquipe(request);

        verify(ttvColabDao, times(1))
                .ajouterOuMettreAJourTtv(null, request.getJourParDefaut(), request.getProjectId());

    }

    @Test
    public void shouldReturnProjectWithRessourcesAndJourTeleTravail() {
        Long idProjet = 1L;
        ProjectDto projet = new ProjectDto();
        projet.setProjectId(idProjet);

        List<RessourceDto> ressources = Arrays.asList(
                new RessourceDto(10L,"username1","nom1","prenom1","email1@gmail.com"),
                new RessourceDto(20L,"username2","nom2","prenom2","email2@gmail.com")
        );

        when(ressourceClient.getProjetById(idProjet)).thenReturn(projet);
        when(ressourceClient.getRessourcesByProjet(idProjet)).thenReturn(ressources);

        when(ttvJoursDao.findJourParDefautByRessource(10L)).thenReturn(1);
        when(ttvJoursDao.findJourParDefautByRessource(20L)).thenReturn(3);

        ProjectDto result = ttvJoursService.getRessourcesForProjet(idProjet);

        assertThat(result).isNotNull();
        assertThat(result.getProjectId()).isEqualTo(idProjet);

        List<DefaultTtvRessourceDto> ttvRessources = result.getRessources();
        assertThat(ttvRessources).hasSize(2);

        assertThat(ttvRessources.get(0).getIdRessource()).isEqualTo(10L);
        assertThat(ttvRessources.get(1).getIdRessource()).isEqualTo(20L);

    }

    @Test
    public void shouldReturnNullIfProjetNotFound() {
        Long idProjet = 999L;

        when(ressourceClient.getProjetById(idProjet)).thenReturn(null);

        ProjectDto result = ttvJoursService.getRessourcesForProjet(idProjet);

        assertThat(result).isNull();
        verify(ressourceClient, times(1)).getProjetById(idProjet);
        verifyNoMoreInteractions(ressourceClient);
    }
    @Test
    public void shouldReturnDtosForCollaborateursByPilote() {
        Long piloteId = 5L;
        int mois = 9;
        int annee = 2025;

        List<RessourceDto> collaborateurs = Arrays.asList(
                RessourceDto.builder().ressourceId(1L).build(),
                RessourceDto.builder().ressourceId(2L).build()
        );

        when(ressourceClient.getRessourcesByPilote(piloteId)).thenReturn(collaborateurs);

        when(ttvColabDao.findJoursByRessourceAndMonthAndYear(1L, mois, annee))
                .thenReturn(Arrays.asList(LocalDate.of(2025, 9, 10)));

        when(ttvColabDao.findJoursByRessourceAndMonthAndYear(2L, mois, annee))
                .thenReturn(Collections.emptyList());

        List<TtvJoursColabDto> result = ttvColabService.getCollaborateursTtvByPilote(piloteId, mois, annee);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getIdRessource()).isEqualTo(1L);
        assertThat(result.get(0).getJoursTeleTravail()).isNotEmpty();
        assertThat(result.get(1).getIdRessource()).isEqualTo(2L);
        assertThat(result.get(1).getJoursTeleTravail()).isEmpty();

        verify(ressourceClient, times(1)).getRessourcesByPilote(piloteId);
        verify(ttvColabDao, times(1)).findJoursByRessourceAndMonthAndYear(1L, mois, annee);
        verify(ttvColabDao, times(1)).findJoursByRessourceAndMonthAndYear(2L, mois, annee);
    }
    @Test
    public void shouldReturnEmptyListWhenInvalidMonthInGetCollaborateursTtvByPilote() {
        Long piloteId = 1L;
        int invalidMois = 15;
        int annee = 2025;

        when(ressourceClient.getRessourcesByPilote(piloteId)).thenReturn(Collections.emptyList());

        List<TtvJoursColabDto> result = ttvColabService.getCollaborateursTtvByPilote(piloteId, invalidMois, annee);

        assertThat(result).isEmpty();

        verify(ressourceClient, times(1)).getRessourcesByPilote(piloteId);
    }
    @Test
    public void shouldHandleEmptyCollaborateursWhenDefinirJourParDefautEquipe() {
        DefaultTtvDayRequest request = new DefaultTtvDayRequest();
        request.setProjectId(15L);
        request.setJourParDefaut(1);

        when(ressourceClient.getRessourcesByProjet(request.getProjectId()))
                .thenReturn(Collections.emptyList());

        ttvColabService.definirJourParDefautEquipe(request);

        verify(ttvColabDao, times(1))
                .ajouterOuMettreAJourTtv(null, request.getJourParDefaut(), request.getProjectId());

        verify(ttvColabDao, times(0))
                .ajouterOuMettreAJourTtv(anyLong(), anyInt(), anyLong());
    }
    @Test
    public void shouldReturnDefaultDayWhenExists() {
        Long projectId = 100L;
        Integer defaultDay = 3;

        when(ttvColabDao.findJourParDefautByProjet(projectId)).thenReturn(defaultDay);

        Integer result = ttvColabService.getJourParDefautByProjet(projectId);

        assertThat(result).isEqualTo(defaultDay);
        verify(ttvColabDao, times(1)).findJourParDefautByProjet(projectId);
    }
    @Test
    public void shouldReturnEmptyListForInvalidMonthAndYear() {
        Long idRessource = 1L;
        int mois = 0;
        int annee = -2025;

        when(ttvColabDao.findJoursByRessourceAndMonthAndYear(idRessource, mois, annee))
                .thenReturn(Collections.emptyList());

        TtvJoursColabDto dto = ttvColabService.getDtoJoursTeletravail(idRessource, mois, annee);

        assertThat(dto.getJoursTeleTravail()).isEmpty();
    }


}


