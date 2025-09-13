package fr.norsys.sinaf.ttv.repository.impl;

import fr.norsys.sinaf.ttv.constants.SqlConstant;
import fr.norsys.sinaf.ttv.dto.TtvDemandeDto;
import fr.norsys.sinaf.ttv.repository.TtvDemandeDao;
import org.apache.log4j.Logger;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

@PropertySource("classpath:sql/ttv_demandes.properties")
@Repository
public class TtvDemandeDaoImpl implements TtvDemandeDao {

    private static final Logger LOGGER = Logger.getLogger(TtvDemandeDaoImpl.class);

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final Environment environment;

    public TtvDemandeDaoImpl(NamedParameterJdbcTemplate jdbcTemplate, Environment environment) {
        this.jdbcTemplate = jdbcTemplate;
        this.environment = environment;
    }

    @Override
    public void insertDemande(TtvDemandeDto demande) {
        String sql = environment.getProperty(SqlConstant.SQL_INSERT_DEMANDE);
        Objects.requireNonNull(sql, "SQL_INSERT_DEMANDE introuvable");

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idRessource", demande.getIdRessource())
                .addValue("typeDemandeId", demande.getTypeDemandeId())
                .addValue("statutId", demande.getStatutId())
                .addValue("dateDebut", demande.getDateDebut())
                .addValue("dateFin", demande.getDateFin())
                .addValue("nombreJours", demande.getNombreJours())
                .addValue("motif", demande.getMotif())
                .addValue("dateDemande", demande.getDateDemande());

        jdbcTemplate.update(sql, params);
        LOGGER.debug("Nouvelle demande TTV insérée pour ressource ID=" + demande.getIdRessource());
    }

    @Override
    public List<TtvDemandeDto> findDemandesByRessource(Long idRessource) {
        String sql = environment.getProperty(SqlConstant.SQL_SELECT_DEMANDES_BY_RESSOURCE);
        Objects.requireNonNull(sql, "SQL introuvable");

        return jdbcTemplate.query(sql, new MapSqlParameterSource("idRessource", idRessource),
                (rs, rowNum) -> mapToDto(rs));
    }

    @Override
    public List<TtvDemandeDto> findAllDemandes() {
        String sql = "SELECT * FROM TTV_DEMANDE";
        return jdbcTemplate.query(sql, (rs, rowNum) -> mapToDto(rs));
    }

    private TtvDemandeDto mapToDto(ResultSet rs) throws SQLException {
        return TtvDemandeDto.builder()
                .idDemande(rs.getLong("ID_DEMANDE"))
                .idRessource(rs.getLong("ID_RESSOURCE"))
                .typeDemandeId(rs.getLong("TYPE_DEMANDE_ID"))
                .statutId(rs.getLong("STATUT_ID"))
                .dateDebut(rs.getDate("DATE_DEBUT").toLocalDate())
                .dateFin(rs.getDate("DATE_FIN").toLocalDate())
                .nombreJours(rs.getInt("NOMBRE_JOURS"))
                .motif(rs.getString("MOTIF"))
                .dateDemande(rs.getTimestamp("DATE_DEMANDE").toLocalDateTime())
                .build();
    }
}
