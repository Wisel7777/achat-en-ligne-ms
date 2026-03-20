package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.AchatsDto;
import com.groupeisi.company.entities.Achats;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.UserAccount;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-20T18:29:37+0000",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 23.0.2 (Amazon.com Inc.)"
)
@Component
public class AchatsMapperImpl implements AchatsMapper {

    @Override
    public AchatsDto toDto(Achats entity) {
        if ( entity == null ) {
            return null;
        }

        AchatsDto.AchatsDtoBuilder achatsDto = AchatsDto.builder();

        achatsDto.productId( entityProductId( entity ) );
        achatsDto.productRef( entityProductRef( entity ) );
        achatsDto.productName( entityProductName( entity ) );
        achatsDto.userId( entityUserId( entity ) );
        achatsDto.userEmail( entityUserEmail( entity ) );
        achatsDto.id( entity.getId() );
        achatsDto.dateP( entity.getDateP() );
        achatsDto.quantity( entity.getQuantity() );

        return achatsDto.build();
    }

    @Override
    public Achats toEntity(AchatsDto dto) {
        if ( dto == null ) {
            return null;
        }

        Achats.AchatsBuilder achats = Achats.builder();

        achats.id( dto.getId() );
        achats.dateP( dto.getDateP() );
        achats.quantity( dto.getQuantity() );

        return achats.build();
    }

    @Override
    public void updateEntityFromDto(AchatsDto dto, Achats entity) {
        if ( dto == null ) {
            return;
        }

        entity.setId( dto.getId() );
        entity.setDateP( dto.getDateP() );
        entity.setQuantity( dto.getQuantity() );
    }

    private Long entityProductId(Achats achats) {
        if ( achats == null ) {
            return null;
        }
        Produits product = achats.getProduct();
        if ( product == null ) {
            return null;
        }
        Long id = product.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityProductRef(Achats achats) {
        if ( achats == null ) {
            return null;
        }
        Produits product = achats.getProduct();
        if ( product == null ) {
            return null;
        }
        String ref = product.getRef();
        if ( ref == null ) {
            return null;
        }
        return ref;
    }

    private String entityProductName(Achats achats) {
        if ( achats == null ) {
            return null;
        }
        Produits product = achats.getProduct();
        if ( product == null ) {
            return null;
        }
        String name = product.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private Long entityUserId(Achats achats) {
        if ( achats == null ) {
            return null;
        }
        UserAccount user = achats.getUser();
        if ( user == null ) {
            return null;
        }
        Long id = user.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityUserEmail(Achats achats) {
        if ( achats == null ) {
            return null;
        }
        UserAccount user = achats.getUser();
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
