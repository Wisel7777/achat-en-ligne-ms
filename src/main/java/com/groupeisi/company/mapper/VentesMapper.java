package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.VentesDto;
import com.groupeisi.company.entities.Ventes;
import org.mapstruct.*;

/**
 * ================================================
 * Mapper Ventes
 * ================================================
 */
@Mapper(componentModel = "spring")
public interface VentesMapper {

    @Mapping(source = "product.id",    target = "productId")
    @Mapping(source = "product.ref",   target = "productRef")
    @Mapping(source = "product.name",  target = "productName")
    @Mapping(source = "user.id",       target = "userId")
    @Mapping(source = "user.email",    target = "userEmail")
    VentesDto toDto(Ventes entity);

    @Mapping(target = "product", ignore = true)
    @Mapping(target = "user",    ignore = true)
    Ventes toEntity(VentesDto dto);

    @Mapping(target = "product", ignore = true)
    @Mapping(target = "user",    ignore = true)
    void updateEntityFromDto(VentesDto dto, @MappingTarget Ventes entity);
}
