package com.pokemon.pokedex.repository;

import com.pokemon.pokedex.domain.Evolution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvolutionRepository extends JpaRepository<Evolution, Long> {

    List<Evolution> findByFromPokemonId(Long fromPokemonId);

    List<Evolution> findByToPokemonId(Long toPokemonId);

    boolean existsByFromPokemonIdAndToPokemonId(Long fromPokemonId, Long toPokemonId);
}
