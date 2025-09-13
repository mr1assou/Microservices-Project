package fr.norsys.sinaf.ttv.client;

import fr.norsys.sinaf.ttv.dto.ProjectDto;
import fr.norsys.sinaf.ttv.dto.TtvJoursColabDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import fr.norsys.sinaf.ttv.dto.RessourceDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ressourceProjet")
public interface RessourceClient {
    @GetMapping("/ressources")
    List<RessourceDto> getAllRessources();
    @GetMapping("/projets/ressources/pilote")
    List<ProjectDto> getProjetsByPiloteId(@RequestParam("resourceId") Long resourceId);
    @GetMapping("/ressources/projets/{idProjet}")
    List<RessourceDto> getRessourcesByProjet(@PathVariable("idProjet") Long idProjet);
    @GetMapping("/ressources")
    RessourceDto getRessourceById(@RequestParam("idRessource") Long idRessource);
    @GetMapping("/projets/by-ressource/{ressourceId}")
    List<ProjectDto> getProjectsByResource(@PathVariable("ressourceId") Long ressourceId);

    @GetMapping("/projets/encours")
    List<ProjectDto> getProjets();

    @GetMapping("/projets/{idProject}")
    ProjectDto getProjetById(@PathVariable Long idProject);
    @GetMapping("/ressources/pilote/{resourceId}")
    List<RessourceDto> getRessourcesByPilote(@PathVariable("resourceId") Long resourceId);

}
