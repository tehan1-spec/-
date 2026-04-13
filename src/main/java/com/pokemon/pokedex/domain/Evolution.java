package com.pokemon.pokedex.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "evolution")
public class Evolution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "from_pokemon_id", nullable = false)
    private Pokemon fromPokemon;

    @ManyToOne(optional = false)
    @JoinColumn(name = "to_pokemon_id", nullable = false)
    private Pokemon toPokemon;

    @Enumerated(EnumType.STRING)
    @Column(name = "evolution_type", nullable = false)
    private EvolutionType evolutionType;

    @Column(name = "condition_text", nullable = false, length = 255)
    private String condition;
}
