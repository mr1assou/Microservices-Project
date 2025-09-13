package fr.norsys.sinaf.ttv.repository;

import fr.norsys.sinaf.ttv.dto.TtvDemandeDto;

import java.util.List;

public interface TtvDemandeDao {
    void insertDemande(TtvDemandeDto demande);
    List<TtvDemandeDto> findDemandesByRessource(Long idRessource);
    List<TtvDemandeDto> findAllDemandes();
}
