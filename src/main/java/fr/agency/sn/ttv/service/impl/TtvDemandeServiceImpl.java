package fr.norsys.sinaf.ttv.service.impl;

import fr.norsys.sinaf.ttv.client.RessourceClient;
import fr.norsys.sinaf.ttv.dto.ProjectDto;
import fr.norsys.sinaf.ttv.dto.RessourceDto;
import fr.norsys.sinaf.ttv.dto.TtvDemandeDto;
import fr.norsys.sinaf.ttv.repository.TtvDemandeDao;
import fr.norsys.sinaf.ttv.service.TtvDemandeService;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TtvDemandeServiceImpl implements TtvDemandeService {

    private static final Logger LOGGER = Logger.getLogger(TtvDemandeServiceImpl.class);

    private final TtvDemandeDao ttvDemandeDao;
    private final RessourceClient ressourceClient;

    public TtvDemandeServiceImpl(TtvDemandeDao ttvDemandeDao, RessourceClient ressourceClient) {
        this.ttvDemandeDao = ttvDemandeDao;
        this.ressourceClient = ressourceClient;
    }

    @Override
    public void ajouterDemande(TtvDemandeDto demande) {
        ttvDemandeDao.insertDemande(demande);
    }

    @Override
    public List<TtvDemandeDto> getDemandesByRessource(Long idRessource) {
        return ttvDemandeDao.findDemandesByRessource(idRessource);
    }

    @Override
    public List<TtvDemandeDto> getDemandesExceptionnelles() {
        return ttvDemandeDao.findAllDemandes().stream()
                .filter(d -> d.getTypeDemandeId() == 2)
                .map(this::infoRessource)
                .collect(Collectors.toList());
    }
    @Override
    public List<TtvDemandeDto> getDemandesReprogrammationByPilote(Long idPilote) {
        return ttvDemandeDao.findAllDemandes().stream()
                .filter(d -> d.getTypeDemandeId() == 1)
                .map(d -> {
                    try {
                        if (d.getIdRessource() == null) return null;

                        infoRessource(d);

                        List<ProjectDto> projetsCollab = ressourceClient.getProjectsByResource(d.getIdRessource());

                        if (projetsCollab != null) {
                            for (ProjectDto projet : projetsCollab) {
                                if (projet != null && projet.getResponsable() != null
                                        && idPilote.equals(projet.getResponsable().getRessourceId())) {
                                    d.setIdResponsable(projet.getResponsable().getRessourceId());
                                    return d;
                                }
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Erreur pour la demande " + d.getIdDemande() + " : " + e.getMessage());
                        return null;
                    }
                    return null;
                })
                .filter(d -> d != null)
                .collect(Collectors.toList());
    }


    private TtvDemandeDto infoRessource(TtvDemandeDto demande) {
        if (demande.getIdRessource() != null) {
            try {
                RessourceDto ressource = ressourceClient.getRessourceById(demande.getIdRessource());
                if (ressource != null) {
                    demande.setNomRessource(ressource.getLastName());
                    demande.setPrenomRessource(ressource.getFirstName());
                }
            } catch (Exception e) {
                LOGGER.error("Erreur récupération ressource " + demande.getIdRessource(), e);
            }
        }
        return demande;
    }
}
