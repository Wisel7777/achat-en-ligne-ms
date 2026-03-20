package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.ProduitsDto;
import com.groupeisi.company.entities.Produits;
import org.mapstruct.*;

/**
 * ================================================
 * Mapper Produits
 * Gère la conversion entre Produits et ProduitsDto
 * ================================================
 * On mappe manuellement les champs imbriqués :
 *   product.user.id  → userId
 *   product.user.email → userEmail
 */
@Mapper(componentModel = "spring")
public interface ProduitsMapper {

    /** Entité → DTO : on extrait userId et userEmail depuis l'objet user */
    @Mapping(source = "user.id",    target = "userId")
    @Mapping(source = "user.email", target = "userEmail")
    ProduitsDto toDto(Produits entity);

    /**
     * DTO → Entité
     * On ignore userId/userEmail car user est résolu dans le Service
     * via UserAccountRepository.findById(dto.getUserId())
     */
    @Mapping(target = "user", ignore = true)
    Produits toEntity(ProduitsDto dto);

    /** Mise à jour partielle */
    @Mapping(target = "user", ignore = true)
    void updateEntityFromDto(ProduitsDto dto, @MappingTarget Produits entity);
}
