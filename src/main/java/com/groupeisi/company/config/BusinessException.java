package com.groupeisi.company.config;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * ================================================
 * Exception métier générale (400 Bad Request)
 * Utilisée pour les règles métier :
 *  - stock insuffisant
 *  - email déjà existant
 *  - quantité invalide, etc.
 * ================================================
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
