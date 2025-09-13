package fr.norsys.sinaf.ttv.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TtvJoursDao {

    List<LocalDate> findJoursByRessourceAndMonthAndYear(Long idRessource, int mois, int annee);
    Map<Long, List<LocalDate>> findAllDaysForAllCollaborateurs();
    void ajouterOuMettreAJourTtv(Long idRessource, Integer jourParDefaut, Long idProjet);
    Integer findJourParDefautByProjet(Long projectId);
    Integer findJourParDefautByRessource(Long idRessource);
}

