package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.VentesDto;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.UserAccount;
import com.groupeisi.company.entities.Ventes;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-20T18:29:37+0000",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 23.0.2 (Amazon.com Inc.)"
)
@Component
public class VentesMapperImpl implements VentesMapper {

    @Override
    public VentesDto toDto(Ventes entity) {
        if ( entity == null ) {
            return null;
        }

        VentesDto.VentesDtoBuilder ventesDto = VentesDto.builder();

        ventesDto.productId( entityProductId( entity ) );
        ventesDto.productRef( entityProductRef( entity ) );
        ventesDto.productName( entityProductName( entity ) );
        ventesDto.userId( entityUserId( entity ) );
        ventesDto.userEmail( entityUserEmail( entity ) );
        ventesDto.id( entity.getId() );
        ventesDto.dateP( entity.getDateP() );
        ventesDto.quantity( entity.getQuantity() );

        return ventesDto.build();
    }

    @Override
    public Ventes toEntity(VentesDto dto) {
        if ( dto == null ) {
            return null;
        }

        Ventes.VentesBuilder ventes = Ventes.builder();

        ventes.id( dto.getId() );
        ventes.dateP( dto.getDateP() );
        ventes.quantity( dto.getQuantity() );

        return ventes.build();
    }

    @Override
    public void updateEntityFromDto(VentesDto dto, Ventes entity) {
        if ( dto == null ) {
            return;
        }

        entity.setId( dto.getId() );
        entity.setDateP( dto.getDateP() );
        entity.setQuantity( dto.getQuantity() );
    }

    private Long entityProductId(Ventes ventes) {
        if ( ventes == null ) {
            return null;
        }
        Produits product = ventes.getProduct();
        if ( product == null ) {
            return null;
        }
        Long id = product.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityProductRef(Ventes ventes) {
        if ( ventes == null ) {
            return null;
        }
        Produits product = ventes.getProduct();
        if ( product == null ) {
            return null;
        }
        String ref = product.getRef();
        if ( ref == null ) {
            return null;
        }
        return ref;
    }

    private String entityProductName(Ventes ventes) {
        if ( ventes == null ) {
            return null;
        }
        Produits product = ventes.getProduct();
        if ( product == null ) {
            return null;
        }
        String name = product.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private Long entityUserId(Ventes ventes) {
        if ( ventes == null ) {
            return null;
        }
        UserAccount user = ventes.getUser();
        if ( user == null ) {
            return null;
        }
        Long id = user.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityUserEmail(Ventes ventes) {
        if ( ventes == null ) {
            return null;
        }
        UserAccount user = ventes.getUser();
        if ( user == null ) {
            return null;
        }
        String email = user.getEmail();
        if ( email == null ) {
            return null;
        }
        return email;
    }
}
