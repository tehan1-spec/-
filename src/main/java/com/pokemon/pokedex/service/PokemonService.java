package com.pokemon.pokedex.service;

import com.pokemon.pokedex.domain.Pokemon;
import com.pokemon.pokedex.domain.PokemonType;
import com.pokemon.pokedex.dto.PokemonDto;
import com.pokemon.pokedex.dto.PokemonEvolutionDto;
import com.pokemon.pokedex.dto.PokemonEvolutionFlatDto;
import com.pokemon.pokedex.exception.PokemonNotFoundException;
import com.pokemon.pokedex.mapper.PokemonMapper;
import com.pokemon.pokedex.repository.PokemonRepository;
import com.pokemon.pokedex.repository.search.PokemonSearchCondition;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PokemonService {

    private final PokemonRepository pokemonRepository;
    private final PokemonMapper pokemonMapper;

    public Page<PokemonDto> getAllPokemons(Pageable pageable) {
        return pokemonRepository.findAll(pageable)
                .map(pokemonMapper::toDto);
    }

    public List<PokemonEvolutionDto> getPokemonsWithEvolutionByFetchJoin() {
        List<Pokemon> pokemons = pokemonRepository.findAllWithEvolutionByFetchJoin();
        return toEvolutionDtos(pokemons);
    }

    public List<PokemonEvolutionDto> getPokemonsWithEvolutionByEntityGraph() {
        List<Pokemon> pokemons = pokemonRepository.findAllWithEvolutionByEntityGraph();
        return toEvolutionDtos(pokemons);
    }

    public List<PokemonEvolutionDto> getPokemonsWithEvolutionByDtoProjection() {
        List<PokemonEvolutionFlatDto> rows = pokemonRepository.findAllEvolutionFlatDtos();
        LinkedHashMap<Long, PokemonEvolutionDto.PokemonEvolutionDtoBuilder> grouped = new LinkedHashMap<>();
        LinkedHashMap<Long, List<Long>> evolutionIdsByPokemon = new LinkedHashMap<>();

        for (PokemonEvolutionFlatDto row : rows) {
            grouped.computeIfAbsent(row.getPokemonId(), key -> PokemonEvolutionDto.builder()
                    .id(row.getPokemonId())
                    .number(row.getNumber())
                    .name(row.getName()));
            evolutionIdsByPokemon.computeIfAbsent(row.getPokemonId(), key -> new java.util.ArrayList<>());
            if (row.getNextEvolutionPokemonId() != null) {
                evolutionIdsByPokemon.get(row.getPokemonId()).add(row.getNextEvolutionPokemonId());
            }
        }

        return grouped.entrySet().stream()
                .map(entry -> entry.getValue()
                        .nextEvolutionPokemonIds(evolutionIdsByPokemon.getOrDefault(entry.getKey(), List.of()))
                        .build())
                .toList();
    }

    public Page<PokemonDto> searchPokemons(PokemonSearchCondition condition, Pageable pageable) {
        return pokemonRepository.search(condition, pageable)
                .map(pokemonMapper::toDto);
    }

    public PokemonDto getPokemonById(Long id) {
        return pokemonMapper.toDto(findPokemonById(id));
    }

    @Cacheable(value = "pokemonByNumber", key = "#number")
    public PokemonDto getPokemonByNumber(Integer number) {
        return pokemonMapper.toDto(findPokemonByNumber(number));
    }

    public List<PokemonDto> searchByName(String name) {
        List<Pokemon> pokemons = pokemonRepository.findByNameContainingIgnoreCase(name);
        if (pokemons.isEmpty()) {
            throw new PokemonNotFoundException("Pokemon not found with name: " + name);
        }
        return pokemonMapper.toDtoList(pokemons);
    }

    public List<PokemonDto> searchByNameAndType(String name, PokemonType type) {
        List<Pokemon> byName = pokemonRepository.findByNameContainingIgnoreCase(name);
        List<Pokemon> filtered = byName.stream()
                .filter(pokemon -> Objects.equals(pokemon.getType1(), type) || Objects.equals(pokemon.getType2(), type))
                .toList();

        if (filtered.isEmpty()) {
            throw new PokemonNotFoundException("Pokemon not found with name and type");
        }
        return pokemonMapper.toDtoList(filtered);
    }

    public List<PokemonDto> getPokemonsByType(PokemonType type) {
        List<Pokemon> pokemons = pokemonRepository.findByType1OrType2(type, type);
        if (pokemons.isEmpty()) {
            throw new PokemonNotFoundException("Pokemon not found with type: " + type);
        }
        return pokemonMapper.toDtoList(pokemons);
    }

    public PokemonDto getRandomPokemon() {
        long totalCount = pokemonRepository.count();
        if (totalCount == 0) {
            throw new PokemonNotFoundException("No pokemon available");
        }

        int randomIndex = ThreadLocalRandom.current().nextInt((int) totalCount);
        Pokemon pokemon = pokemonRepository.findAll(Pageable.ofSize(1).withPage(randomIndex))
                .stream()
                .findFirst()
                .orElseThrow(() -> new PokemonNotFoundException("Failed to pick random pokemon"));
        return pokemonMapper.toDto(pokemon);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "pokemonByNumber", allEntries = true)
    })
    public PokemonDto createPokemon(PokemonDto pokemonDto) {
        Pokemon pokemon = pokemonMapper.toEntity(pokemonDto);
        return pokemonMapper.toDto(pokemonRepository.save(pokemon));
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "pokemonByNumber", key = "#number"),
            @CacheEvict(value = "pokemonByNumber", allEntries = true)
    })
    public PokemonDto updatePokemon(Integer number, PokemonDto updateRequest) {
        Pokemon pokemon = findPokemonByNumber(number);
        pokemonMapper.updateEntityFromDto(updateRequest, pokemon);
        return pokemonMapper.toDto(pokemonRepository.save(pokemon));
    }

    @Transactional
    @CacheEvict(value = "pokemonByNumber", key = "#number")
    public void deletePokemon(Integer number) {
        Pokemon pokemon = findPokemonByNumber(number);
        pokemonRepository.delete(pokemon);
    }

    private Pokemon findPokemonById(Long id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> new PokemonNotFoundException("Pokemon not found with id: " + id));
    }

    private Pokemon findPokemonByNumber(Integer number) {
        return pokemonRepository.findByNumber(number)
                .orElseThrow(() -> new PokemonNotFoundException("Pokemon not found with number: " + number));
    }

    private List<PokemonEvolutionDto> toEvolutionDtos(List<Pokemon> pokemons) {
        return pokemons.stream()
                .map(pokemon -> PokemonEvolutionDto.builder()
                        .id(pokemon.getId())
                        .number(pokemon.getNumber())
                        .name(pokemon.getName())
                        .nextEvolutionPokemonIds(
                                pokemon.getNextEvolutions().stream()
                                        .map(evolution -> evolution.getToPokemon().getId())
                                        .toList()
                        )
                        .build())
                .toList();
    }
}
