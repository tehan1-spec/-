package com.pokemon.pokedex.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class PokemonEvolutionDto {

    private Long id;
    private Integer number;
    private String name;
    private List<Long> nextEvolutionPokemonIds;
}
