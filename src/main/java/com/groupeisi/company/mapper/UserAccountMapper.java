package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.UserAccountDto;
import com.groupeisi.company.entities.UserAccount;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

/**
 * ================================================
 * Mapper UserAccount
 * MapStruct génère automatiquement l'implémentation
 * à la compilation via les annotations
 * ================================================
 * componentModel = "spring" : Permet l'injection @Autowired
 */
@Mapper(componentModel = "spring")
public interface UserAccountMapper {

    /** Entité → DTO */
    UserAccountDto toDto(UserAccount entity);

    /** DTO → Entité */
    UserAccount toEntity(UserAccountDto dto);

    /**
     * Mise à jour d'une entité existante depuis un DTO
     * @MappingTarget : indique que c'est une mise à jour partielle
     */
    void updateEntityFromDto(UserAccountDto dto, @MappingTarget UserAccount entity);
}
