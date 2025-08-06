package com.aluracursos.desafio.model;

import com.fasterxml.jackson.annotation.JsonAlias;

public record DatosAutor(
        String name,
        @JsonAlias("birth_year") int añoNacimiento,
        @JsonAlias("death_year") int añoMuerte
) {}