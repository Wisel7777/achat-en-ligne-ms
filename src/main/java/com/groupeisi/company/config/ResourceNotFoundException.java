package com.groupeisi.company.config;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * ================================================
 * Exception métier : Ressource introuvable (404)
 * ================================================
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " introuvable avec l'id : " + id);
    }

    public ResourceNotFoundException(String resource, String field, Object value) {
        super(resource + " introuvable avec " + field + " = " + value);
    }
}
