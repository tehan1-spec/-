package com.pokemon.pokedex.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Builder.Default;

import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "pokemon")
public class Pokemon {

    // 포켓몬 안녕
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(name = "number", nullable = false, unique = true)
    private Integer number;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "english_name", nullable = false)
    private String englishName;

    @Enumerated(EnumType.STRING)
    @Column(name = "type1", nullable = false)
    private PokemonType type1;

    @Enumerated(EnumType.STRING)
    @Column(name = "type2")
    private PokemonType type2;

    @Column(name = "hp", nullable = false)
    private Integer hp;

    @Column(name = "attack", nullable = false)
    private Integer attack;

    @Column(name = "defense", nullable = false)
    private Integer defense;

    @Column(name = "special_attack", nullable = false)
    private Integer specialAttack;

    @Column(name = "special_defense", nullable = false)
    private Integer specialDefense;

    @Column(name = "speed", nullable = false)
    private Integer speed;

    @Column(name = "generation", nullable = false)
    private Integer generation;

    @Column(name = "description", nullable = false, length = 2000)
    private String description;

    @Column(name = "image_url", nullable = false, length = 1000)
    private String imageUrl;

    @Default
    @JsonIgnore
    @OneToMany(mappedBy = "fromPokemon")
    private List<Evolution> nextEvolutions = new ArrayList<>();

    @Default
    @JsonIgnore
    @OneToMany(mappedBy = "toPokemon")
    private List<Evolution> previousEvolutions = new ArrayList<>();

    public void updateFrom(Pokemon source) {
        this.number = source.number;
        this.name = source.name;
        this.englishName = source.englishName;
        this.type1 = source.type1;
        this.type2 = source.type2;
        this.hp = source.hp;
        this.attack = source.attack;
        this.defense = source.defense;
        this.specialAttack = source.specialAttack;
        this.specialDefense = source.specialDefense;
        this.speed = source.speed;
        this.generation = source.generation;
        this.description = source.description;
        this.imageUrl = source.imageUrl;
    }
}
