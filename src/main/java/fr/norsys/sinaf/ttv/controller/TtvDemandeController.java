package fr.norsys.sinaf.ttv.controller;

import fr.norsys.sinaf.ttv.client.RessourceClient;
import fr.norsys.sinaf.ttv.dto.TtvDemandeDto;
import fr.norsys.sinaf.ttv.service.TtvDemandeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/demandes")
public class TtvDemandeController {

    private final TtvDemandeService demandeService;

    public TtvDemandeController(TtvDemandeService demandeService) {
        this.demandeService = demandeService;
    }

    @PostMapping("")
    public ResponseEntity<Void> ajouterDemande(@RequestBody TtvDemandeDto demandeDto) {
        demandeService.ajouterDemande(demandeDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/mesdemandes")
    public ResponseEntity<List<TtvDemandeDto>> getMesDemandes(@RequestParam Long idRessource) {
        List<TtvDemandeDto> demandes = demandeService.getDemandesByRessource(idRessource);
        return ResponseEntity.ok(demandes);
    }

    @GetMapping("/rh")
    public ResponseEntity<List<TtvDemandeDto>> getDemandesExceptionnelles() {
        List<TtvDemandeDto> demandes = demandeService.getDemandesExceptionnelles();
        return ResponseEntity.ok(demandes);
    }

    @GetMapping("/pilote/{idPilote}")
    public ResponseEntity<List<TtvDemandeDto>> getDemandesReprogrammationByPilote(@PathVariable Long idPilote) {
        List<TtvDemandeDto> demandes = demandeService.getDemandesReprogrammationByPilote(idPilote);
        return ResponseEntity.ok(demandes);
    }

}
