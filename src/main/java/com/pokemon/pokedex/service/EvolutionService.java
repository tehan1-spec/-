package com.pokemon.pokedex.service;

import com.pokemon.pokedex.domain.Evolution;
import com.pokemon.pokedex.domain.Pokemon;
import com.pokemon.pokedex.dto.PokemonDto;
import com.pokemon.pokedex.exception.PokemonNotFoundException;
import com.pokemon.pokedex.mapper.PokemonMapper;
import com.pokemon.pokedex.repository.EvolutionRepository;
import com.pokemon.pokedex.repository.PokemonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EvolutionService {

    private final EvolutionRepository evolutionRepository;
    private final PokemonRepository pokemonRepository;
    private final PokemonMapper pokemonMapper;

    public List<PokemonDto> getEvolutionChain(Long pokemonId) {
        Pokemon target = pokemonRepository.findById(pokemonId)
                .orElseThrow(() -> new PokemonNotFoundException("Pokemon not found with id: " + pokemonId));

        Set<Long> visited = new LinkedHashSet<>();
        List<Pokemon> chain = new ArrayList<>();

        Long rootId = findRootPokemonId(target.getId(), new LinkedHashSet<>());
        collectChain(rootId, visited, chain);

        return pokemonMapper.toDtoList(chain);
    }

    public boolean canEvolve(Long fromPokemonId, Long toPokemonId) {
        assertPokemonExists(fromPokemonId);
        assertPokemonExists(toPokemonId);
        return canReach(fromPokemonId, toPokemonId, new LinkedHashSet<>());
    }

    public boolean canAddEvolutionWithoutCycle(Long fromPokemonId, Long toPokemonId) {
        assertPokemonExists(fromPokemonId);
        assertPokemonExists(toPokemonId);

        if (fromPokemonId.equals(toPokemonId)) {
            return false;
        }

        if (evolutionRepository.existsByFromPokemonIdAndToPokemonId(fromPokemonId, toPokemonId)) {
            return false;
        }

        // Prevent circular reference: to -> ... -> from already exists.
        return !canReach(toPokemonId, fromPokemonId, new LinkedHashSet<>());
    }

    private void collectChain(Long pokemonId, Set<Long> visited, List<Pokemon> chain) {
        if (!visited.add(pokemonId)) {
            return;
        }

        Pokemon pokemon = pokemonRepository.findById(pokemonId)
                .orElseThrow(() -> new PokemonNotFoundException("Pokemon not found with id: " + pokemonId));
        chain.add(pokemon);

        List<Evolution> nextEvolutions = evolutionRepository.findByFromPokemonId(pokemonId);
        for (Evolution evolution : nextEvolutions) {
            collectChain(evolution.getToPokemon().getId(), visited, chain);
        }
    }

    private Long findRootPokemonId(Long pokemonId, Set<Long> path) {
        if (!path.add(pokemonId)) {
            return pokemonId;
        }

        List<Evolution> previousEvolutions = evolutionRepository.findByToPokemonId(pokemonId);
        if (previousEvolutions.isEmpty()) {
            return pokemonId;
        }

        return findRootPokemonId(previousEvolutions.get(0).getFromPokemon().getId(), path);
    }

    private boolean canReach(Long currentId, Long targetId, Set<Long> visited) {
        if (currentId.equals(targetId)) {
            return true;
        }
        if (!visited.add(currentId)) {
            return false;
        }

        List<Evolution> nextEvolutions = evolutionRepository.findByFromPokemonId(currentId);
        for (Evolution evolution : nextEvolutions) {
            Long nextId = evolution.getToPokemon().getId();
            if (canReach(nextId, targetId, visited)) {
                return true;
            }
        }
        return false;
    }

    private void assertPokemonExists(Long pokemonId) {
        if (!pokemonRepository.existsById(pokemonId)) {
            throw new PokemonNotFoundException("Pokemon not found with id: " + pokemonId);
        }
    }
}
