package com.pokemon.pokedex.dto;

import com.pokemon.pokedex.domain.PokemonType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PokemonDto {

    private Long id;
    private Integer number;
    private String name;
    private String englishName;
    private PokemonType type1;
    private PokemonType type2;
    private Integer hp;
    private Integer attack;
    private Integer defense;
    private Integer specialAttack;
    private Integer specialDefense;
    private Integer speed;
    private Integer generation;
    private String description;
    private String imageUrl;
}
