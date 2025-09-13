package fr.norsys.sinaf.ttv.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DefaultTtvRessourceDto {
    @JsonAlias("ressourceId")
    private Long idRessource;
    private Integer joursTeleTravail;
}
