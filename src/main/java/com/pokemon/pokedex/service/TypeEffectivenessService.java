package com.pokemon.pokedex.service;

import com.pokemon.pokedex.domain.Pokemon;
import com.pokemon.pokedex.domain.PokemonType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TypeEffectivenessService {

    private final TypeEffectivenessCalculator typeEffectivenessCalculator;

    public double calculateDamageMultiplier(PokemonType attackType, Pokemon defensePokemon) {
        return typeEffectivenessCalculator.calculate(attackType, defensePokemon);
    }
}
