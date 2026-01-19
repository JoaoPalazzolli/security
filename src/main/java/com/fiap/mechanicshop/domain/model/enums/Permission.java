package com.fiap.mechanicshop.domain.model.enums;

import lombok.Getter;

@Getter
public enum Permission {

    MENU("PERM_MENU"),
    VEHICLE("PERM_VEHICLE"),
    USER("PERM_USER"),
    VEHICLE_PART("PERM_VEHICLE_PART"),
    ORDER("PERM_ORDER"),
    SERVICE_ORDER("PERM_SERVICE_ORDER"),
    CUSTOMER("PERM_CUSTOMER");

    private final String authority;

    Permission(String authority){
        this.authority = authority;
    }
}
