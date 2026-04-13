package com.pokemon.pokedex.controller;

import com.pokemon.pokedex.dto.PokemonDto;
import com.pokemon.pokedex.dto.PokemonEvolutionDto;
import com.pokemon.pokedex.domain.PokemonType;
import com.pokemon.pokedex.exception.PokemonNotFoundException;
import com.pokemon.pokedex.repository.search.PokemonSearchCondition;
import com.pokemon.pokedex.service.PokemonService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/pokemons")
public class PokemonController {

    private final PokemonService pokemonService;

    @GetMapping
    public ResponseEntity<Page<PokemonDto>> getAllPokemons(Pageable pageable) {
        return ResponseEntity.ok(pokemonService.getAllPokemons(pageable));
    }

    @GetMapping("/{number}")
    public ResponseEntity<PokemonDto> getPokemonByNumber(@PathVariable Integer number) {
        return ResponseEntity.ok(pokemonService.getPokemonByNumber(number));
    }

    @GetMapping("/with-evolution/fetch-join")
    public ResponseEntity<List<PokemonEvolutionDto>> getWithEvolutionByFetchJoin() {
        return ResponseEntity.ok(pokemonService.getPokemonsWithEvolutionByFetchJoin());
    }

    @GetMapping("/with-evolution/entity-graph")
    public ResponseEntity<List<PokemonEvolutionDto>> getWithEvolutionByEntityGraph() {
        return ResponseEntity.ok(pokemonService.getPokemonsWithEvolutionByEntityGraph());
    }

    @GetMapping("/with-evolution/dto-projection")
    public ResponseEntity<List<PokemonEvolutionDto>> getWithEvolutionByDtoProjection() {
        return ResponseEntity.ok(pokemonService.getPokemonsWithEvolutionByDtoProjection());
    }

    @GetMapping("/search")
    public ResponseEntity<Page<PokemonDto>> searchPokemons(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) PokemonType type,
            Pageable pageable
    ) {
        if ((name == null || name.isBlank()) && type == null) {
            return ResponseEntity.badRequest().build();
        }

        PokemonSearchCondition condition = PokemonSearchCondition.builder()
                .name(name)
                .types(type == null ? null : List.of(type))
                .build();

        return ResponseEntity.ok(pokemonService.searchPokemons(condition, pageable));
    }

    @PostMapping
    public ResponseEntity<PokemonDto> createPokemon(@RequestBody PokemonDto pokemon) {
        PokemonDto created = pokemonService.createPokemon(pokemon);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{number}")
                .buildAndExpand(created.getNumber())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{number}")
    public ResponseEntity<PokemonDto> updatePokemon(@PathVariable Integer number, @RequestBody PokemonDto pokemon) {
        PokemonDto updated = pokemonService.updatePokemon(number, pokemon);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{number}")
    public ResponseEntity<Void> deletePokemon(@PathVariable Integer number) {
        pokemonService.deletePokemon(number);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(PokemonNotFoundException.class)
    public ResponseEntity<Map<String, String>> handlePokemonNotFound(PokemonNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", exception.getMessage()));
    }
}
