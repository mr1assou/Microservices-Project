package fr.norsys.sinaf.ttv.controller;
import fr.norsys.sinaf.ttv.client.RessourceClient;
import fr.norsys.sinaf.ttv.dto.DefaultTtvDayRequest;
import fr.norsys.sinaf.ttv.dto.ProjectDto;
import fr.norsys.sinaf.ttv.dto.ProjetEquipeDto;
import fr.norsys.sinaf.ttv.dto.RessourceDto;
import fr.norsys.sinaf.ttv.dto.TtvJoursColabDto;
import fr.norsys.sinaf.ttv.service.TtvJoursService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/jours")
public class TtvJoursController {

    private final TtvJoursService ttvService;
    private final RessourceClient ressourceClient;

    public TtvJoursController(TtvJoursService ttvService, RessourceClient ressourceClient) {
        this.ttvService = ttvService;
        this.ressourceClient = ressourceClient;
    }

    @GetMapping("")
    public ResponseEntity<TtvJoursColabDto> getJoursTeletravailPourCollaborateur(
            @RequestParam Long idRessource,
            @RequestParam int mois,
            @RequestParam int annee) {

        TtvJoursColabDto dto = ttvService.getDtoJoursTeletravail(idRessource, mois, annee);
        return ResponseEntity.ok(dto);
    }


    @GetMapping("/equipes/{idProjet}")
    public ResponseEntity<ProjetEquipeDto> getEquipeByProjetId(@PathVariable Long idProjet) {
        ProjectDto projet = ttvService.getRessourcesForProjet(idProjet);
        if (projet == null) {
            return ResponseEntity.notFound().build();
        }

        ProjetEquipeDto response = ProjetEquipeDto.builder()
                .projectId(projet.getProjectId())
                .ressources(projet.getRessources()) // maintenant c’est List<DefaultTtvRessourceDto>
                .build();

        return ResponseEntity.ok(response);
    }



    @GetMapping("/collaborateurs")
    public ResponseEntity<List<TtvJoursColabDto>> getAllDaysForAllCollaborateurs() {
        List<TtvJoursColabDto> result = ttvService.getAllDtosForAllCollaborateurs();
        return ResponseEntity.ok(result);
    }


    @PostMapping("/defaut")
    public ResponseEntity<Void> setDefaultTeletravailDayForTeam(@RequestBody DefaultTtvDayRequest request) {
        ttvService.definirJourParDefautEquipe(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/projet/defaut")
    public ResponseEntity<Integer> getJourParDefautPourProjet(@RequestParam Long projectId) {
        Integer jourIndex = ttvService.getJourParDefautByProjet(projectId);
        return ResponseEntity.ok(jourIndex);
    }
    @GetMapping("/pilote/{piloteId}")
    public ResponseEntity<List<TtvJoursColabDto>> getCollaborateursTtvByPilote(
            @PathVariable Long piloteId,
            @RequestParam int mois,
            @RequestParam int annee) {

        List<RessourceDto> collaborateurs = ressourceClient.getRessourcesByPilote(piloteId);

        List<TtvJoursColabDto> result = collaborateurs.stream()
                .map(c -> ttvService.getDtoJoursTeletravail(c.getRessourceId(), mois, annee))
                .collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }


}
