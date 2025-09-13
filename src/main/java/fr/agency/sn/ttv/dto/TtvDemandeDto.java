package fr.norsys.sinaf.ttv.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TtvDemandeDto {
    private Long idDemande;
    private Long idRessource;
    private Long typeDemandeId;
    private Long statutId;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer nombreJours;
    private String motif;
    private LocalDateTime dateDemande;
    private String nomRessource;
    private String prenomRessource;
    private Long idResponsable;
}
