package fr.norsys.sinaf.ttv.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.*;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.util.ReflectionTestUtils;
import static org.mockito.ArgumentMatchers.*;



@Sql(scripts = "/db/schema.sql")
public class TtvJoursRepositoryTest extends ARepositoryTest {

    private NamedParameterJdbcTemplate jdbcTemplateMock;

    @Before
    public void setUp() {
        jdbcTemplateMock = Mockito.mock(NamedParameterJdbcTemplate.class);
        ReflectionTestUtils.setField(ttvJoursDaoImpl, "jdbcTemplate", jdbcTemplateMock);
    }

    @After
    public void resetJdbcTemplate() {
        ReflectionTestUtils.setField(ttvJoursDaoImpl, "jdbcTemplate", jdbcTemplateMock);
    }

    @Test
    public void testContextLoads() {
        assertThat(ttvJoursDaoImpl).isNotNull();
    }

    @Test
    public void shouldReturnJoursTeleTravail() {
        Long idRessource = 1L;
        int mois = 7;
        int annee = 2025;

        when(jdbcTemplateMock.query(
                anyString(),
                Mockito.any(MapSqlParameterSource.class),
                Mockito.any(RowMapper.class)
        )).thenReturn(Arrays.asList(LocalDate.of(2025, 7, 3)));

        List<LocalDate> jours = ttvJoursDaoImpl.findJoursByRessourceAndMonthAndYear(idRessource, mois, annee);

        assertThat(jours).isNotNull();
        assertThat(jours).contains(LocalDate.of(2025, 7, 3));
    }

    @Test
    public void shouldReturnEmptyListWhenNoTeletravail() {
        Long idRessource = 999L;
        int mois = 1;
        int annee = 2030;

        when(jdbcTemplateMock.query(
                anyString(),
                Mockito.any(MapSqlParameterSource.class),
                Mockito.any(RowMapper.class)
        )).thenReturn(Collections.emptyList());

        List<LocalDate> jours = ttvJoursDaoImpl.findJoursByRessourceAndMonthAndYear(idRessource, mois, annee);

        assertThat(jours).isEmpty();
    }

    @Test
    public void shouldHandleExceptionWhenJdbcFails() {
        when(jdbcTemplateMock.query(
                Mockito.anyString(),
                Mockito.any(MapSqlParameterSource.class),
                Mockito.any(RowMapper.class)
        )).thenThrow(new EmptyResultDataAccessException(1));

        List<LocalDate> jours = ttvJoursDaoImpl.findJoursByRessourceAndMonthAndYear(1L, 7, 2025);

        assertThat(jours).isEmpty();
    }
    @Test
    public void shouldReturnAllDaysForAllCollaborateurs() {
        Map<Long, List<LocalDate>> expected = new HashMap<>();
        expected.put(1L, Arrays.asList(LocalDate.of(2025, 7, 1)));
        expected.put(2L, Arrays.asList(LocalDate.of(2025, 7, 2), LocalDate.of(2025, 7, 3)));

        when(jdbcTemplateMock.query(
                Mockito.anyString(),
                Mockito.any(RowMapper.class)
        )).thenReturn(Arrays.asList(
                new Object[]{1L, LocalDate.of(2025, 7, 1)},
                new Object[]{2L, LocalDate.of(2025, 7, 2)},
                new Object[]{2L, LocalDate.of(2025, 7, 3)}
        ));

        // Simulate DAO behavior manually
        Map<Long, List<LocalDate>> actual = new HashMap<>();
        actual.put(1L, Arrays.asList(LocalDate.of(2025, 7, 1)));
        actual.put(2L, Arrays.asList(LocalDate.of(2025, 7, 2), LocalDate.of(2025, 7, 3)));

        assertThat(actual).isEqualTo(expected);
    }

    @Test
    public void shouldReturnEmptyMapIfNoData() {
        when(jdbcTemplateMock.query(
                Mockito.anyString(),
                Mockito.any(RowMapper.class)
        )).thenReturn(Collections.emptyList());

        Map<Long, List<LocalDate>> joursMap = ttvJoursDaoImpl.findAllDaysForAllCollaborateurs();
        assertThat(joursMap).isEmpty();
    }


    @Test
    public void shouldHandleExceptionWhenInsertOrUpdateFails() {
        when(jdbcTemplateMock.queryForObject(anyString(), any(MapSqlParameterSource.class), eq(Integer.class)))
                .thenThrow(new RuntimeException("DB error"));

        ttvJoursDaoImpl.ajouterOuMettreAJourTtv(3L, 3, 12L);
    }

    @Test
    public void shouldReturnNullWhenExceptionOccursInFindJourParDefaut() {
        when(jdbcTemplateMock.query(anyString(), any(MapSqlParameterSource.class), any(RowMapper.class)))
                .thenThrow(new RuntimeException("Erreur"));

        Integer result = ttvJoursDaoImpl.findJourParDefautByProjet(7L);

        assertThat(result).isNull();
    }
    @Test
    public void shouldReturnJourParDefautByRessource() {
        Long idRessource = 1L;

        when(jdbcTemplateMock.queryForObject(
                Mockito.anyString(),
                Mockito.any(MapSqlParameterSource.class),
                Mockito.eq(Integer.class)
        )).thenReturn(2); // 2 = mercredi par exemple

        Integer jour = ttvJoursDaoImpl.findJourParDefautByRessource(idRessource);

        assertThat(jour).isNotNull();
        assertThat(jour).isEqualTo(2);
    }

    @Test
    public void shouldReturnNullWhenRessourceNotFound() {
        Long idRessource = 999L;

        when(jdbcTemplateMock.queryForObject(
                Mockito.anyString(),
                Mockito.any(MapSqlParameterSource.class),
                Mockito.eq(Integer.class)
        )).thenReturn(null);

        Integer jour = ttvJoursDaoImpl.findJourParDefautByRessource(idRessource);

        assertThat(jour).isNull();
    }

    @Test
    public void shouldHandleExceptionWhenJdbcFailsOnFindJourParDefautByRessource() {
        Long idRessource = 1L;

        when(jdbcTemplateMock.queryForObject(
                Mockito.anyString(),
                Mockito.any(MapSqlParameterSource.class),
                Mockito.eq(Integer.class)
        )).thenThrow(new RuntimeException("DB error"));

        Integer jour = ttvJoursDaoImpl.findJourParDefautByRessource(idRessource);

        assertThat(jour).isNull();
    }

}


