package com.pokemon.pokedex.mapper;

import com.pokemon.pokedex.domain.Pokemon;
import com.pokemon.pokedex.dto.PokemonDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.BeanMapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PokemonMapper {

    PokemonDto toDto(Pokemon pokemon);

    @Mapping(target = "nextEvolutions", ignore = true)
    @Mapping(target = "previousEvolutions", ignore = true)
    Pokemon toEntity(PokemonDto pokemonDto);

    List<PokemonDto> toDtoList(List<Pokemon> pokemons);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "nextEvolutions", ignore = true)
    @Mapping(target = "previousEvolutions", ignore = true)
    void updateEntityFromDto(PokemonDto pokemonDto, @MappingTarget Pokemon pokemon);
}
