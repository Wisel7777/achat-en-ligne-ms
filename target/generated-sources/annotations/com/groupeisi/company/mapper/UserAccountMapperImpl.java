package com.groupeisi.company.mapper;

import com.groupeisi.company.dto.UserAccountDto;
import com.groupeisi.company.entities.UserAccount;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-03-20T18:29:38+0000",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 23.0.2 (Amazon.com Inc.)"
)
@Component
public class UserAccountMapperImpl implements UserAccountMapper {

    @Override
    public UserAccountDto toDto(UserAccount entity) {
        if ( entity == null ) {
            return null;
        }

        UserAccountDto.UserAccountDtoBuilder userAccountDto = UserAccountDto.builder();

        userAccountDto.id( entity.getId() );
        userAccountDto.email( entity.getEmail() );
        userAccountDto.password( entity.getPassword() );
        userAccountDto.role( entity.getRole() );

        return userAccountDto.build();
    }

    @Override
    public UserAccount toEntity(UserAccountDto dto) {
        if ( dto == null ) {
            return null;
        }

        UserAccount.UserAccountBuilder userAccount = UserAccount.builder();

        userAccount.id( dto.getId() );
        userAccount.email( dto.getEmail() );
        userAccount.password( dto.getPassword() );
        userAccount.role( dto.getRole() );

        return userAccount.build();
    }

    @Override
    public void updateEntityFromDto(UserAccountDto dto, UserAccount entity) {
        if ( dto == null ) {
            return;
        }

        entity.setId( dto.getId() );
        entity.setEmail( dto.getEmail() );
        entity.setPassword( dto.getPassword() );
        entity.setRole( dto.getRole() );
    }
}
