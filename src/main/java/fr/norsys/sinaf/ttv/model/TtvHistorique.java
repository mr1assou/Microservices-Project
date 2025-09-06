package fr.norsys.sinaf.ttv.model;

import java.time.LocalDate;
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
public class TtvHistorique {
    private Long idDemande;
    private Long idHistorique;
    private Long idRessource;
    private LocalDate dateTtv;
    private TypeDemande typeDemande;
    private Statut statut;
}
