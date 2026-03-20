package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.ProduitsDto;
import com.groupeisi.company.entities.Produits;
import com.groupeisi.company.entities.UserAccount;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-20T18:29:38+0000",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 23.0.2 (Amazon.com Inc.)"
)
@Component
public class ProduitsMapperImpl implements ProduitsMapper {

    @Override
    public ProduitsDto toDto(Produits entity) {
        if ( entity == null ) {
            return null;
        }

        ProduitsDto.ProduitsDtoBuilder produitsDto = ProduitsDto.builder();

        produitsDto.userId( entityUserId( entity ) );
        produitsDto.userEmail( entityUserEmail( entity ) );
        produitsDto.id( entity.getId() );
        produitsDto.ref( entity.getRef() );
        produitsDto.name( entity.getName() );
        produitsDto.stock( entity.getStock() );

        return produitsDto.build();
    }

    @Override
    public Produits toEntity(ProduitsDto dto) {
        if ( dto == null ) {
            return null;
        }

        Produits.ProduitsBuilder produits = Produits.builder();

        produits.id( dto.getId() );
        produits.ref( dto.getRef() );
        produits.name( dto.getName() );
        produits.stock( dto.getStock() );

        return produits.build();
    }

    @Override
    public void updateEntityFromDto(ProduitsDto dto, Produits entity) {
        if ( dto == null ) {
            return;
        }

        entity.setId( dto.getId() );
        entity.setRef( dto.getRef() );
        entity.setName( dto.getName() );
        entity.setStock( dto.getStock() );
    }

    private Long entityUserId(Produits produits) {
        if ( produits == null ) {
            return null;
        }
        UserAccount user = produits.getUser();
        if ( user == null ) {
            return null;
        }
        Long id = user.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityUserEmail(Produits produits) {
        if ( produits == null ) {
            return null;
        }
        UserAccount user = produits.getUser();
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
