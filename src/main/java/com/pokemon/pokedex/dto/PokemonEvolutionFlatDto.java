package com.pokemon.pokedex.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PokemonEvolutionFlatDto {

    private Long pokemonId;
    private Integer number;
    private String name;
    private Long nextEvolutionPokemonId;
}
