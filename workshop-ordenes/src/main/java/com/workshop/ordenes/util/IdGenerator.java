package com.workshop.ordenes.util;

import lombok.experimental.UtilityClass;

import java.util.UUID;

/** Generador de identificadores. Centralizado aqui para no repetir UUID.randomUUID() en cada servicio. */
@UtilityClass
public class IdGenerator {

    public String newId() {
        return UUID.randomUUID().toString();
    }
}
