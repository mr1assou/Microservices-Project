package fr.norsys.sinaf.ttv.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjetEquipeDto {
        private Long projectId;
        private List<DefaultTtvRessourceDto> ressources;
}
