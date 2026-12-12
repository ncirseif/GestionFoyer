package tn.esprim.gestionfoyer.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprim.gestionfoyer.dto.EtudiantRequestDto;
import tn.esprim.gestionfoyer.dto.EtudiantResponseDto;
import tn.esprim.gestionfoyer.entities.Etudiant;

import java.time.LocalDate;
import java.util.Date;

@Mapper(componentModel = "spring")
public interface EtudiantMapper {

    // RequestDto -> entite : l'id et les reservations ne viennent pas du client
    @Mapping(target = "idEtudiant", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    Etudiant toEntity(EtudiantRequestDto dto);

    // entite -> ResponseDto : MapStruct copie les champs de meme nom
    EtudiantResponseDto toResponseDto(Etudiant etudiant);

    // Utilisee automatiquement pour dateNaissance (LocalDate -> Date de l'entite)
    default Date toSqlDate(LocalDate date) {
        return date == null ? null : java.sql.Date.valueOf(date);
    }
}
