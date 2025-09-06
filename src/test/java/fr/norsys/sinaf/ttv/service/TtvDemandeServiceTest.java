package fr.norsys.sinaf.ttv.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import fr.norsys.sinaf.ttv.client.RessourceClient;
import fr.norsys.sinaf.ttv.dto.ProjectDto;
import fr.norsys.sinaf.ttv.dto.RessourceDto;
import fr.norsys.sinaf.ttv.dto.TtvDemandeDto;
import fr.norsys.sinaf.ttv.repository.TtvDemandeDao;
import fr.norsys.sinaf.ttv.service.impl.TtvDemandeServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RunWith(SpringJUnit4ClassRunner.class)
public class TtvDemandeServiceTest {

    @Mock
    private TtvDemandeDao ttvDemandeDao;

    @Mock
    private RessourceClient ressourceClient;

    @InjectMocks
    private TtvDemandeServiceImpl ttvDemandeService;

    private TtvDemandeDto demande1;
    private TtvDemandeDto demande2;

    @Before
    public void setUp() {
        ttvDemandeService = new TtvDemandeServiceImpl(ttvDemandeDao, ressourceClient);

        demande1 = TtvDemandeDto.builder()
                .idDemande(1L)
                .idRessource(1L)
                .typeDemandeId(1L) // reprogrammation
                .dateDebut(LocalDate.of(2025, 8, 20))
                .dateFin(LocalDate.of(2025, 8, 21))
                .dateDemande(LocalDateTime.of(2025, 8, 19, 10, 0))
                .motif("Travail à distance")
                .build();

        demande2 = TtvDemandeDto.builder()
                .idDemande(2L)
                .idRessource(2L)
                .typeDemandeId(2L) // exceptionnelle
                .dateDebut(LocalDate.of(2025, 8, 22))
                .dateFin(LocalDate.of(2025, 8, 22))
                .dateDemande(LocalDateTime.of(2025, 8, 21, 9, 0))
                .motif("Télétravail")
                .build();
    }

    @Test
    public void shouldAddDemande() {
        doNothing().when(ttvDemandeDao).insertDemande(demande1);

        ttvDemandeService.ajouterDemande(demande1);

        verify(ttvDemandeDao, times(1)).insertDemande(demande1);
    }

    @Test
    public void shouldReturnDemandesByRessource() {
        when(ttvDemandeDao.findDemandesByRessource(1L)).thenReturn(Collections.singletonList(demande1));

        List<TtvDemandeDto> result = ttvDemandeService.getDemandesByRessource(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMotif()).isEqualTo("Travail à distance");
    }

    @Test
    public void shouldReturnDemandesExceptionnelles() {
        when(ttvDemandeDao.findAllDemandes()).thenReturn(Arrays.asList(demande1, demande2));
        when(ressourceClient.getRessourceById(2L)).thenReturn(RessourceDto.builder()
                .ressourceId(2L)
                .lastName("Dupont")
                .firstName("Jean")
                .build());

        List<TtvDemandeDto> result = ttvDemandeService.getDemandesExceptionnelles();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNomRessource()).isEqualTo("Dupont");
        assertThat(result.get(0).getPrenomRessource()).isEqualTo("Jean");
    }

    @Test
    public void shouldReturnDemandesReprogrammationByPilote() {
        ProjectDto projet = ProjectDto.builder()
                .projectId(100L)
                .responsable(RessourceDto.builder().ressourceId(10L).build())
                .build();

        when(ttvDemandeDao.findAllDemandes()).thenReturn(Collections.singletonList(demande1));
        when(ressourceClient.getProjectsByResource(1L)).thenReturn(Collections.singletonList(projet));

        List<TtvDemandeDto> result = ttvDemandeService.getDemandesReprogrammationByPilote(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIdResponsable()).isEqualTo(10L);
    }

    @Test
    public void shouldHandleNullIdRessourceInReprogrammation() {
        TtvDemandeDto d = TtvDemandeDto.builder().typeDemandeId(1L).idRessource(null).build();
        when(ttvDemandeDao.findAllDemandes()).thenReturn(Collections.singletonList(d));

        List<TtvDemandeDto> result = ttvDemandeService.getDemandesReprogrammationByPilote(10L);

        assertThat(result).isEmpty();
    }
}
