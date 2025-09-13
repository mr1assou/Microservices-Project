package fr.norsys.sinaf.ttv.service;

import fr.norsys.sinaf.ttv.dto.DefaultTtvDayRequest;
import fr.norsys.sinaf.ttv.dto.TtvJoursColabDto;
import fr.norsys.sinaf.ttv.dto.ProjectDto;

import java.time.LocalDate;
import java.util.List;


public interface TtvJoursService {

    TtvJoursColabDto getDtoJoursTeletravail(Long idRessource, int mois, int annee);
    List<TtvJoursColabDto> getAllDtosForAllCollaborateurs();
    void definirJourParDefautEquipe(DefaultTtvDayRequest request);
    Integer getJourParDefautByProjet(Long projectId);
    List<TtvJoursColabDto> getCollaborateursTtvByPilote(Long piloteId, int mois, int annee);

    Integer getDaysTtvByRessourceId(Long idRessource);
    ProjectDto getRessourcesForProjet(Long idProjet);
}

