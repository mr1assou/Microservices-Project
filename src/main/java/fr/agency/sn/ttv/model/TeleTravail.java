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
public class TeleTravail {
    private Long idTtv;
    private Long idRessource;
    private LocalDate jourParDefaut;
    private Integer scoreTtv;
}
