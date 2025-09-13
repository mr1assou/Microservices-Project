package fr.norsys.sinaf.ttv.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TtvDemande {
    private Long idDemande;
    private Long idRessource;
    private TypeDemande typeDemande;
    private Statut statut;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Integer nombreJours;
    private String motif;
    private LocalDateTime dateDemande;
}
