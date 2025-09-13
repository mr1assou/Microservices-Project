package fr.norsys.sinaf.ttv.service;

import fr.norsys.sinaf.ttv.dto.TtvDemandeDto;

import java.util.List;

public interface TtvDemandeService {
    void ajouterDemande(TtvDemandeDto demande);
    List<TtvDemandeDto> getDemandesByRessource(Long idRessource);
    List<TtvDemandeDto> getDemandesExceptionnelles();
    List<TtvDemandeDto> getDemandesReprogrammationByPilote(Long idPilote);
}
