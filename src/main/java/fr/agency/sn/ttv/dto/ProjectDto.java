package fr.norsys.sinaf.ttv.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectDto {
    private Long projectId;
    private String label;
    private String status;
    private ClientDto client;
    private Long teletravailId;
    private LocalDate jourParDefaut;
    private List<DefaultTtvRessourceDto> ressources;
    private List<RessourceDto> ressources_dto;
    private RessourceDto responsable;

}
