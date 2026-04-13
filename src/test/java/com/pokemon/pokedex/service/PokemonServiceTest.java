package com.pokemon.pokedex.service;

import com.pokemon.pokedex.domain.Pokemon;
import com.pokemon.pokedex.domain.PokemonType;
import com.pokemon.pokedex.dto.PokemonDto;
import com.pokemon.pokedex.exception.PokemonNotFoundException;
import com.pokemon.pokedex.mapper.PokemonMapper;
import com.pokemon.pokedex.repository.PokemonRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PokemonServiceTest {

    @Mock
    private PokemonRepository pokemonRepository;

    @Mock
    private PokemonMapper pokemonMapper;

    @InjectMocks
    private PokemonService pokemonService;

    @Test
    @DisplayName("전체 포켓몬 조회(페이징) 성공")
    void getAllPokemons_withPaging_returnsMappedPage() {
        Pageable pageable = PageRequest.of(0, 2);
        Pokemon pikachu = pokemon(25, "피카츄");
        Pokemon raichu = pokemon(26, "라이츄");
        Page<Pokemon> pokemonPage = new PageImpl<>(List.of(pikachu, raichu), pageable, 2);
        PokemonDto pikachuDto = pokemonDto(25, "피카츄");
        PokemonDto raichuDto = pokemonDto(26, "라이츄");

        given(pokemonRepository.findAll(pageable)).willReturn(pokemonPage);
        given(pokemonMapper.toDto(pikachu)).willReturn(pikachuDto);
        given(pokemonMapper.toDto(raichu)).willReturn(raichuDto);

        Page<PokemonDto> result = pokemonService.getAllPokemons(pageable);

        assertThat(result.getContent()).containsExactly(pikachuDto, raichuDto);
        assertThat(result.getTotalElements()).isEqualTo(2);
        verify(pokemonRepository).findAll(pageable);
        verify(pokemonMapper).toDto(pikachu);
        verify(pokemonMapper).toDto(raichu);
    }

    @Test
    @DisplayName("도감 번호로 조회 성공")
    void getPokemonByNumber_whenExists_returnsMappedDto() {
        Integer number = 25;
        Pokemon pokemon = pokemon(number, "피카츄");
        PokemonDto pokemonDto = pokemonDto(number, "피카츄");

        given(pokemonRepository.findByNumber(number)).willReturn(Optional.of(pokemon));
        given(pokemonMapper.toDto(pokemon)).willReturn(pokemonDto);

        PokemonDto result = pokemonService.getPokemonByNumber(number);

        assertThat(result).isEqualTo(pokemonDto);
        verify(pokemonRepository).findByNumber(number);
        verify(pokemonMapper).toDto(pokemon);
    }

    @Test
    @DisplayName("도감 번호로 조회 실패 시 예외 발생")
    void getPokemonByNumber_whenNotFound_throwsException() {
        Integer number = 9999;
        given(pokemonRepository.findByNumber(number)).willReturn(Optional.empty());

        assertThatThrownBy(() -> pokemonService.getPokemonByNumber(number))
                .isInstanceOf(PokemonNotFoundException.class)
                .hasMessage("Pokemon not found with number: " + number);

        verify(pokemonRepository).findByNumber(number);
    }

    @Test
    @DisplayName("이름 검색 결과가 있을 때 DTO 목록 반환")
    void searchByName_whenResultExists_returnsMappedDtos() {
        String name = "피카";
        List<Pokemon> pokemons = List.of(pokemon(25, "피카츄"));
        List<PokemonDto> pokemonDtos = List.of(pokemonDto(25, "피카츄"));

        given(pokemonRepository.findByNameContainingIgnoreCase(name)).willReturn(pokemons);
        given(pokemonMapper.toDtoList(pokemons)).willReturn(pokemonDtos);

        List<PokemonDto> result = pokemonService.searchByName(name);

        assertThat(result).containsExactlyElementsOf(pokemonDtos);
        verify(pokemonRepository).findByNameContainingIgnoreCase(name);
        verify(pokemonMapper).toDtoList(pokemons);
    }

    @Test
    @DisplayName("이름 검색 결과가 없을 때 예외 발생")
    void searchByName_whenNoResult_throwsException() {
        String name = "없는포켓몬";
        given(pokemonRepository.findByNameContainingIgnoreCase(name)).willReturn(List.of());

        assertThatThrownBy(() -> pokemonService.searchByName(name))
                .isInstanceOf(PokemonNotFoundException.class)
                .hasMessage("Pokemon not found with name: " + name);

        verify(pokemonRepository).findByNameContainingIgnoreCase(name);
    }

    private Pokemon pokemon(Integer number, String name) {
        return Pokemon.builder()
                .id((long) number)
                .number(number)
                .name(name)
                .englishName("english-" + name)
                .type1(PokemonType.ELECTRIC)
                .hp(50)
                .attack(55)
                .defense(40)
                .specialAttack(50)
                .specialDefense(50)
                .speed(90)
                .generation(1)
                .description("desc")
                .imageUrl("https://example.com/" + number)
                .build();
    }

    private PokemonDto pokemonDto(Integer number, String name) {
        return PokemonDto.builder()
                .id((long) number)
                .number(number)
                .name(name)
                .englishName("english-" + name)
                .type1(PokemonType.ELECTRIC)
                .hp(50)
                .attack(55)
                .defense(40)
                .specialAttack(50)
                .specialDefense(50)
                .speed(90)
                .generation(1)
                .description("desc")
                .imageUrl("https://example.com/" + number)
                .build();
    }
}
