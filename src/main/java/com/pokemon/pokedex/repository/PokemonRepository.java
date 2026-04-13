package com.pokemon.pokedex.repository;

import com.pokemon.pokedex.domain.Pokemon;
import com.pokemon.pokedex.domain.PokemonType;
import com.pokemon.pokedex.dto.PokemonEvolutionFlatDto;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PokemonRepository extends JpaRepository<Pokemon, Long>, PokemonRepositoryCustom {

    Optional<Pokemon> findByNumber(Integer number);

    List<Pokemon> findByName(String name);

    List<Pokemon> findByNameContainingIgnoreCase(String name);

    List<Pokemon> findByType1OrType2(PokemonType type1, PokemonType type2);

    @Query("""
            select distinct p
            from Pokemon p
            left join fetch p.nextEvolutions e
            left join fetch e.toPokemon
            """)
    List<Pokemon> findAllWithEvolutionByFetchJoin();

    @EntityGraph(attributePaths = {"nextEvolutions", "nextEvolutions.toPokemon"})
    @Query("select p from Pokemon p")
    List<Pokemon> findAllWithEvolutionByEntityGraph();

    @Query("""
            select new com.pokemon.pokedex.dto.PokemonEvolutionFlatDto(
                p.id,
                p.number,
                p.name,
                e.toPokemon.id
            )
            from Pokemon p
            left join p.nextEvolutions e
            """)
    List<PokemonEvolutionFlatDto> findAllEvolutionFlatDtos();
}
