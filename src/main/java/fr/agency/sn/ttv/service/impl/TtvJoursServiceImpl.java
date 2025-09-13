package fr.norsys.sinaf.ttv.service.impl;

import com.sun.xml.internal.messaging.saaj.util.SAAJUtil;
import fr.norsys.sinaf.ttv.client.RessourceClient;
import fr.norsys.sinaf.ttv.dto.*;
import fr.norsys.sinaf.ttv.repository.TtvJoursDao;
import fr.norsys.sinaf.ttv.service.TtvJoursService;

import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class TtvJoursServiceImpl implements TtvJoursService {

    private final TtvJoursDao ttvJoursDao;
    private final RessourceClient ressourceClient;
    private final Logger logger = Logger.getLogger(TtvJoursServiceImpl.class);


    public TtvJoursServiceImpl(TtvJoursDao ttvJoursDao, RessourceClient ressourceClient) {
        this.ttvJoursDao = ttvJoursDao;
        this.ressourceClient = ressourceClient;
    }

    @Override
    public TtvJoursColabDto getDtoJoursTeletravail(Long idRessource, int mois, int annee) {
        List<LocalDate> jours = ttvJoursDao.findJoursByRessourceAndMonthAndYear(idRessource, mois, annee);
        return TtvJoursColabDto.builder()
                .idRessource(idRessource)
                .joursTeleTravail(jours)
                .build();
    }
    @Override
    public Integer getDaysTtvByRessourceId(Long idRessource) {
        return ttvJoursDao.findJourParDefautByRessource(idRessource);
    }

    @Override
    public List<TtvJoursColabDto> getAllDtosForAllCollaborateurs() {
        Map<Long, List<LocalDate>> joursMap = ttvJoursDao.findAllDaysForAllCollaborateurs();
        return joursMap.entrySet().stream()
                .map(entry -> TtvJoursColabDto.builder()
                        .idRessource(entry.getKey())
                        .joursTeleTravail(entry.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public void definirJourParDefautEquipe(DefaultTtvDayRequest request) {
        Long projectId = request.getProjectId();
        Integer jourParDefautIndex = request.getJourParDefaut();
        try {
            ttvJoursDao.ajouterOuMettreAJourTtv(null, jourParDefautIndex, projectId);
            List<RessourceDto> collaborateurs = ressourceClient.getRessourcesByProjet(projectId);
            for (RessourceDto ressource : collaborateurs) {
                Long idRessource = ressource.getRessourceId();
                logger.info("Définition jour par défaut (index=" + jourParDefautIndex + ") pour ressource: " + idRessource + " projet: " + projectId);
                ttvJoursDao.ajouterOuMettreAJourTtv(idRessource, jourParDefautIndex, projectId);
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la définition du jour par défaut (index) pour l'équipe du projet " + projectId, e);
        }
    }

    @Override
    public Integer getJourParDefautByProjet(Long projectId) {
        return ttvJoursDao.findJourParDefautByProjet(projectId);
    }

    private void loadRessources(ProjectDto projet) {
        List<RessourceDto> ressources = ressourceClient.getRessourcesByProjet(projet.getProjectId());

        List<DefaultTtvRessourceDto> ttvRessources = new ArrayList<>();

        for (RessourceDto r : ressources) {
            Integer jourParDefaut = ttvJoursDao.findJourParDefautByRessource(r.getRessourceId());

            ttvRessources.add(DefaultTtvRessourceDto.builder()
                    .idRessource(r.getRessourceId())
                    .joursTeleTravail(jourParDefaut)
                    .build());
        }

        projet.setRessources(ttvRessources);
    }

    @Override
    public ProjectDto getRessourcesForProjet(Long idProjet) {
        ProjectDto projet = ressourceClient.getProjetById(idProjet);
        if (projet == null) {
            return null;
        }
        loadRessources(projet);
        return projet;
    }
    @Override
    public List<TtvJoursColabDto> getCollaborateursTtvByPilote(Long piloteId, int mois, int annee) {
        List<RessourceDto> collaborateurs = ressourceClient.getRessourcesByPilote(piloteId);

        return collaborateurs.stream()
                .map(c -> getDtoJoursTeletravail(c.getRessourceId(), mois, annee))
                .collect(Collectors.toList());
    }

}