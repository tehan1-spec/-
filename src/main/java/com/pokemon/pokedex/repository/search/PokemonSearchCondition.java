package com.pokemon.pokedex.repository.search;

import com.pokemon.pokedex.domain.PokemonType;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class PokemonSearchCondition {

    private String name;
    private List<PokemonType> types;
    private Integer minHp;
    private Integer maxHp;
    private Integer generation;
}
