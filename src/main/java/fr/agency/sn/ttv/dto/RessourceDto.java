package fr.norsys.sinaf.ttv.dto;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RessourceDto {
    private Long ressourceId;
    private String username;
    private String firstName;
    private String lastName;
    private String email;
}