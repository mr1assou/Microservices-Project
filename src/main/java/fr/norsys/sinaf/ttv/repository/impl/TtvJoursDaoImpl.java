package fr.norsys.sinaf.ttv.repository.impl;
import fr.norsys.sinaf.ttv.constants.SqlConstant;

import fr.norsys.sinaf.ttv.repository.TtvJoursDao;
import org.apache.log4j.Logger;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;


import java.sql.Date;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;


@Repository
@PropertySource("classpath:sql/ttv_days.properties")
public class TtvJoursDaoImpl implements TtvJoursDao {


    private final Environment environment;
    private final Logger logger = Logger.getLogger(TtvJoursDaoImpl.class);

    private NamedParameterJdbcTemplate jdbcTemplate;

    public TtvJoursDaoImpl(Environment environment, NamedParameterJdbcTemplate jdbcTemplate) {

        this.environment = environment;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<LocalDate> findJoursByRessourceAndMonthAndYear(Long idRessource, int mois, int annee) {
        logger.debug("TtvColabDaoImpl findJoursByRessourceAndMonthAndYear");

        String sql = environment.getProperty(SqlConstant.SELECT_JOURS_TELETRAVAIL);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idRessource", idRessource)
                .addValue("mois", mois)
                .addValue("annee", annee);

        try {
            return jdbcTemplate.query(sql, params, getRowMapper());
        } catch (Exception e) {
            logger.error("Erreur lors de l'exécution de la requête jours télétravail", e);
            return Collections.emptyList();
        }
    }

    @Override
    public Map<Long, List<LocalDate>> findAllDaysForAllCollaborateurs() {
        logger.debug("TtvColabDaoImpl findAllDayssForAllCollaborateurs");
        String sql = environment.getProperty(SqlConstant.SELECT_JOURS_TELETRAVAIL_ALL_RESSOURCES);
        Map<Long, List<LocalDate>> result = new HashMap<>();
        jdbcTemplate.query(sql, new MapSqlParameterSource(), rs -> {
            Long id = rs.getLong("ID_RESSOURCE");
            Date date = rs.getDate("JOUR_PAR_DEFAUT");
            if (date != null) {
                result.computeIfAbsent(id, k -> new ArrayList<>()).add(date.toLocalDate());
            }
        });
        return result;
    }

    @Override
    public void ajouterOuMettreAJourTtv(Long idRessource, Integer jourParDefautIndex, Long idProjet) {
        if (idRessource == null) {
            String checkSql = environment.getProperty(SqlConstant.CHECK_TTV_PROJET_EXISTENCE);
            String insertSql = environment.getProperty(SqlConstant.INSERT_TTV_PROJET);
            String updateSql = environment.getProperty(SqlConstant.UPDATE_TTV_PROJET);

            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("idProjet", idProjet)
                    .addValue("jour", jourParDefautIndex);

            try {
                Integer count = jdbcTemplate.queryForObject(checkSql, params, Integer.class);
                if (count != null && count > 0) {
                    logger.debug("Mise à jour TTV_PROJET pour projet " + idProjet);
                    jdbcTemplate.query(updateSql, params, getRowMapper());
                } else {
                    logger.debug("Insertion TTV_PROJET pour projet " + idProjet);
                    jdbcTemplate.query(insertSql, params, getRowMapper());
                }
            } catch (Exception e) {
                logger.error("Erreur lors de l'insertion/mise à jour TTV_PROJET pour projet " + idProjet, e);
            }
        } else {
            // Mise à jour ou insertion dans TELETRAVAIL_RESSOURCE
            String checkSql = environment.getProperty(SqlConstant.CHECK_TTV_RESSOURCE_EXISTENCE);
            String insertSql = environment.getProperty(SqlConstant.INSERT_TTV_RESSOURCE);
            String updateSql = environment.getProperty(SqlConstant.UPDATE_TTV_RESSOURCE);

            MapSqlParameterSource params = new MapSqlParameterSource()
                    .addValue("idRessource", idRessource)
                    .addValue("jour", jourParDefautIndex);

            try {
                Integer count = jdbcTemplate.queryForObject(checkSql, params, Integer.class);
                if (count != null && count > 0) {
                    logger.debug("Mise à jour TTV_RESSOURCE pour ressource " + idRessource);
                    jdbcTemplate.query(updateSql, params, getRowMapper());
                } else {
                    logger.debug("Insertion TTV_RESSOURCE pour ressource " + idRessource);
                    jdbcTemplate.query(insertSql, params, getRowMapper());
                }
            } catch (Exception e) {
                logger.error("Erreur lors de l'insertion/mise à jour TTV_RESSOURCE pour ressource " + idRessource, e);
            }
        }
    }

    @Override
    public Integer findJourParDefautByProjet(Long projectId) {
        String sql = environment.getProperty(SqlConstant.SELECT_JOUR_PAR_DEFAUT_BY_PROJET);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idProjet", projectId);

        try {
            List<Integer> result = jdbcTemplate.query(sql, params, (rs, rowNum) -> rs.getInt("JOUR_PAR_DEFAUT"));
            return result.isEmpty() ? null : result.get(0);
        } catch (Exception e) {
            logger.error("Erreur lors de la récupération du jour par défaut pour le projet " + projectId, e);
            return null;
        }
    }

    private RowMapper<LocalDate> getRowMapper() {
        return (rs, rowNum) -> {
            Date date = rs.getDate("JOUR_PAR_DEFAUT");
            return date != null ? date.toLocalDate() : null;
        };
    }
    @Override
    public Integer findJourParDefautByRessource(Long idRessource) {
        logger.debug("TtvColabDaoImpl findJourParDefautByRessource");

        String sql = environment.getProperty(SqlConstant.SELECT_JOURS_TELETRAVAIL_RESSOURCE);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idRessource", idRessource);

        try {
            return jdbcTemplate.queryForObject(sql, params, Integer.class);
        } catch (Exception e) {
            logger.error("Erreur lors de l'exécution de la requête jour télétravail par ressource", e);
            return null;
        }
    }

}
