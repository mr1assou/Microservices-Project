package fr.norsys.sinaf.ttv.repository;

import fr.norsys.sinaf.ttv.constants.SqlConstant;
import fr.norsys.sinaf.ttv.dto.TtvDemandeDto;
import fr.norsys.sinaf.ttv.repository.impl.TtvDemandeDaoImpl;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class TtvDemandeRepositoryTest {

    private TtvDemandeDaoImpl ttvDemandeDaoImpl;
    private NamedParameterJdbcTemplate jdbcTemplateMock;
    private Environment environmentMock;

    @Before
    public void setUp() {
        jdbcTemplateMock = Mockito.mock(NamedParameterJdbcTemplate.class);
        environmentMock = Mockito.mock(Environment.class);

        ttvDemandeDaoImpl = new TtvDemandeDaoImpl(jdbcTemplateMock, environmentMock);
    }

    @Test
    public void testInsertDemande_shouldCallJdbcTemplateUpdate() {
        TtvDemandeDto demande = TtvDemandeDto.builder()
                .idRessource(1L)
                .typeDemandeId(2L)
                .statutId(3L)
                .dateDebut(LocalDate.of(2025, 8, 1))
                .dateFin(LocalDate.of(2025, 8, 3))
                .nombreJours(3)
                .motif("Télétravail")
                .dateDemande(LocalDateTime.of(2025, 8, 1, 10, 0))
                .build();

        when(environmentMock.getProperty(SqlConstant.SQL_INSERT_DEMANDE))
                .thenReturn("INSERT INTO TTV_DEMANDE(...) VALUES (...)");

        ttvDemandeDaoImpl.insertDemande(demande);

        verify(jdbcTemplateMock, times(1)).update(anyString(), any(MapSqlParameterSource.class));
    }

    @Test
    public void testFindDemandesByRessource_shouldReturnList() {
        Long idRessource = 1L;

        when(environmentMock.getProperty(SqlConstant.SQL_SELECT_DEMANDES_BY_RESSOURCE))
                .thenReturn("SELECT * FROM TTV_DEMANDE WHERE ID_RESSOURCE = :idRessource");

        TtvDemandeDto dto = TtvDemandeDto.builder()
                .idDemande(10L)
                .idRessource(idRessource)
                .typeDemandeId(2L)
                .statutId(3L)
                .dateDebut(LocalDate.of(2025, 8, 1))
                .dateFin(LocalDate.of(2025, 8, 2))
                .nombreJours(2)
                .motif("Test")
                .dateDemande(LocalDateTime.of(2025, 8, 1, 12, 0))
                .build();

        when(jdbcTemplateMock.query(anyString(), any(MapSqlParameterSource.class), any(RowMapper.class)))
                .thenReturn(Collections.singletonList(dto));

        List<TtvDemandeDto> result = ttvDemandeDaoImpl.findDemandesByRessource(idRessource);

        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIdRessource()).isEqualTo(idRessource);
    }

    @Test
    public void testFindAllDemandes_shouldReturnAllDemandes() {
        TtvDemandeDto dto1 = TtvDemandeDto.builder()
                .idDemande(1L)
                .idRessource(1L)
                .motif("Test 1")
                .build();

        TtvDemandeDto dto2 = TtvDemandeDto.builder()
                .idDemande(2L)
                .idRessource(2L)
                .motif("Test 2")
                .build();

        when(jdbcTemplateMock.query(anyString(), any(RowMapper.class)))
                .thenReturn(Arrays.asList(dto1, dto2));

        List<TtvDemandeDto> result = ttvDemandeDaoImpl.findAllDemandes();

        assertThat(result).hasSize(2);
        assertThat(result).extracting("idDemande").containsExactly(1L, 2L);
    }

    @Test
    public void testFindDemandesByRessource_shouldReturnEmptyListWhenNoData() {
        when(environmentMock.getProperty(SqlConstant.SQL_SELECT_DEMANDES_BY_RESSOURCE))
                .thenReturn("SELECT ...");

        when(jdbcTemplateMock.query(anyString(), any(MapSqlParameterSource.class), any(RowMapper.class)))
                .thenReturn(Collections.emptyList());

        List<TtvDemandeDto> result = ttvDemandeDaoImpl.findDemandesByRessource(999L);

        assertThat(result).isEmpty();
    }

    @Test(expected = NullPointerException.class)
    public void testInsertDemande_shouldThrowIfSqlNotFound() {
        TtvDemandeDto demande = TtvDemandeDto.builder()
                .idRessource(1L)
                .build();

        when(environmentMock.getProperty(SqlConstant.SQL_INSERT_DEMANDE)).thenReturn(null);

        ttvDemandeDaoImpl.insertDemande(demande);
    }
}
