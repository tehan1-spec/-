package com.pokemon.pokedex.repository;

import com.pokemon.pokedex.domain.Pokemon;
import com.pokemon.pokedex.repository.search.PokemonSearchCondition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PokemonRepositoryCustom {

    Page<Pokemon> search(PokemonSearchCondition condition, Pageable pageable);
}
