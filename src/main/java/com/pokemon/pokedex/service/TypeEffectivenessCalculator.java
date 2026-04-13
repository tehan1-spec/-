package com.pokemon.pokedex.service;

import com.pokemon.pokedex.domain.Pokemon;
import com.pokemon.pokedex.domain.PokemonType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

@Component
public class TypeEffectivenessCalculator {

    private static final Map<PokemonType, Map<PokemonType, Double>> TYPE_CHART = createTypeChart();

    public double calculate(PokemonType attackType, Pokemon defensePokemon) {
        if (attackType == null || defensePokemon == null) {
            return 1.0d;
        }

        double first = getMultiplier(attackType, defensePokemon.getType1());
        PokemonType secondType = defensePokemon.getType2();
        return secondType == null ? first : first * getMultiplier(attackType, secondType);
    }

    public double calculate(PokemonType attackType, PokemonType defenseType1, PokemonType defenseType2) {
        if (attackType == null) {
            return 1.0d;
        }
        double first = getMultiplier(attackType, defenseType1);
        return defenseType2 == null ? first : first * getMultiplier(attackType, defenseType2);
    }

    private double getMultiplier(PokemonType attackType, PokemonType defenseType) {
        if (attackType == null || defenseType == null) {
            return 1.0d;
        }
        return TYPE_CHART.getOrDefault(attackType, Map.of()).getOrDefault(defenseType, 1.0d);
    }

    // Based on Gen 6+ (Fairy included) official type-effectiveness table.
    private static Map<PokemonType, Map<PokemonType, Double>> createTypeChart() {
        Map<PokemonType, Map<PokemonType, Double>> chart = new EnumMap<>(PokemonType.class);

        put(chart, PokemonType.NORMAL, PokemonType.ROCK, 0.5);
        put(chart, PokemonType.NORMAL, PokemonType.GHOST, 0.0);
        put(chart, PokemonType.NORMAL, PokemonType.STEEL, 0.5);

        put(chart, PokemonType.FIRE, PokemonType.GRASS, 2.0);
        put(chart, PokemonType.FIRE, PokemonType.ICE, 2.0);
        put(chart, PokemonType.FIRE, PokemonType.BUG, 2.0);
        put(chart, PokemonType.FIRE, PokemonType.STEEL, 2.0);
        put(chart, PokemonType.FIRE, PokemonType.FIRE, 0.5);
        put(chart, PokemonType.FIRE, PokemonType.WATER, 0.5);
        put(chart, PokemonType.FIRE, PokemonType.ROCK, 0.5);
        put(chart, PokemonType.FIRE, PokemonType.DRAGON, 0.5);

        put(chart, PokemonType.WATER, PokemonType.FIRE, 2.0);
        put(chart, PokemonType.WATER, PokemonType.GROUND, 2.0);
        put(chart, PokemonType.WATER, PokemonType.ROCK, 2.0);
        put(chart, PokemonType.WATER, PokemonType.WATER, 0.5);
        put(chart, PokemonType.WATER, PokemonType.GRASS, 0.5);
        put(chart, PokemonType.WATER, PokemonType.DRAGON, 0.5);

        put(chart, PokemonType.ELECTRIC, PokemonType.WATER, 2.0);
        put(chart, PokemonType.ELECTRIC, PokemonType.FLYING, 2.0);
        put(chart, PokemonType.ELECTRIC, PokemonType.ELECTRIC, 0.5);
        put(chart, PokemonType.ELECTRIC, PokemonType.GRASS, 0.5);
        put(chart, PokemonType.ELECTRIC, PokemonType.DRAGON, 0.5);
        put(chart, PokemonType.ELECTRIC, PokemonType.GROUND, 0.0);

        put(chart, PokemonType.GRASS, PokemonType.WATER, 2.0);
        put(chart, PokemonType.GRASS, PokemonType.GROUND, 2.0);
        put(chart, PokemonType.GRASS, PokemonType.ROCK, 2.0);
        put(chart, PokemonType.GRASS, PokemonType.FIRE, 0.5);
        put(chart, PokemonType.GRASS, PokemonType.GRASS, 0.5);
        put(chart, PokemonType.GRASS, PokemonType.POISON, 0.5);
        put(chart, PokemonType.GRASS, PokemonType.FLYING, 0.5);
        put(chart, PokemonType.GRASS, PokemonType.BUG, 0.5);
        put(chart, PokemonType.GRASS, PokemonType.DRAGON, 0.5);
        put(chart, PokemonType.GRASS, PokemonType.STEEL, 0.5);

        put(chart, PokemonType.ICE, PokemonType.GRASS, 2.0);
        put(chart, PokemonType.ICE, PokemonType.GROUND, 2.0);
        put(chart, PokemonType.ICE, PokemonType.FLYING, 2.0);
        put(chart, PokemonType.ICE, PokemonType.DRAGON, 2.0);
        put(chart, PokemonType.ICE, PokemonType.FIRE, 0.5);
        put(chart, PokemonType.ICE, PokemonType.WATER, 0.5);
        put(chart, PokemonType.ICE, PokemonType.ICE, 0.5);
        put(chart, PokemonType.ICE, PokemonType.STEEL, 0.5);

        put(chart, PokemonType.FIGHTING, PokemonType.NORMAL, 2.0);
        put(chart, PokemonType.FIGHTING, PokemonType.ICE, 2.0);
        put(chart, PokemonType.FIGHTING, PokemonType.ROCK, 2.0);
        put(chart, PokemonType.FIGHTING, PokemonType.DARK, 2.0);
        put(chart, PokemonType.FIGHTING, PokemonType.STEEL, 2.0);
        put(chart, PokemonType.FIGHTING, PokemonType.POISON, 0.5);
        put(chart, PokemonType.FIGHTING, PokemonType.FLYING, 0.5);
        put(chart, PokemonType.FIGHTING, PokemonType.PSYCHIC, 0.5);
        put(chart, PokemonType.FIGHTING, PokemonType.BUG, 0.5);
        put(chart, PokemonType.FIGHTING, PokemonType.FAIRY, 0.5);
        put(chart, PokemonType.FIGHTING, PokemonType.GHOST, 0.0);

        put(chart, PokemonType.POISON, PokemonType.GRASS, 2.0);
        put(chart, PokemonType.POISON, PokemonType.FAIRY, 2.0);
        put(chart, PokemonType.POISON, PokemonType.POISON, 0.5);
        put(chart, PokemonType.POISON, PokemonType.GROUND, 0.5);
        put(chart, PokemonType.POISON, PokemonType.ROCK, 0.5);
        put(chart, PokemonType.POISON, PokemonType.GHOST, 0.5);
        put(chart, PokemonType.POISON, PokemonType.STEEL, 0.0);

        put(chart, PokemonType.GROUND, PokemonType.FIRE, 2.0);
        put(chart, PokemonType.GROUND, PokemonType.ELECTRIC, 2.0);
        put(chart, PokemonType.GROUND, PokemonType.POISON, 2.0);
        put(chart, PokemonType.GROUND, PokemonType.ROCK, 2.0);
        put(chart, PokemonType.GROUND, PokemonType.STEEL, 2.0);
        put(chart, PokemonType.GROUND, PokemonType.GRASS, 0.5);
        put(chart, PokemonType.GROUND, PokemonType.BUG, 0.5);
        put(chart, PokemonType.GROUND, PokemonType.FLYING, 0.0);

        put(chart, PokemonType.FLYING, PokemonType.GRASS, 2.0);
        put(chart, PokemonType.FLYING, PokemonType.FIGHTING, 2.0);
        put(chart, PokemonType.FLYING, PokemonType.BUG, 2.0);
        put(chart, PokemonType.FLYING, PokemonType.ELECTRIC, 0.5);
        put(chart, PokemonType.FLYING, PokemonType.ROCK, 0.5);
        put(chart, PokemonType.FLYING, PokemonType.STEEL, 0.5);

        put(chart, PokemonType.PSYCHIC, PokemonType.FIGHTING, 2.0);
        put(chart, PokemonType.PSYCHIC, PokemonType.POISON, 2.0);
        put(chart, PokemonType.PSYCHIC, PokemonType.PSYCHIC, 0.5);
        put(chart, PokemonType.PSYCHIC, PokemonType.STEEL, 0.5);
        put(chart, PokemonType.PSYCHIC, PokemonType.DARK, 0.0);

        put(chart, PokemonType.BUG, PokemonType.GRASS, 2.0);
        put(chart, PokemonType.BUG, PokemonType.PSYCHIC, 2.0);
        put(chart, PokemonType.BUG, PokemonType.DARK, 2.0);
        put(chart, PokemonType.BUG, PokemonType.FIRE, 0.5);
        put(chart, PokemonType.BUG, PokemonType.FIGHTING, 0.5);
        put(chart, PokemonType.BUG, PokemonType.POISON, 0.5);
        put(chart, PokemonType.BUG, PokemonType.FLYING, 0.5);
        put(chart, PokemonType.BUG, PokemonType.GHOST, 0.5);
        put(chart, PokemonType.BUG, PokemonType.STEEL, 0.5);
        put(chart, PokemonType.BUG, PokemonType.FAIRY, 0.5);

        put(chart, PokemonType.ROCK, PokemonType.FIRE, 2.0);
        put(chart, PokemonType.ROCK, PokemonType.ICE, 2.0);
        put(chart, PokemonType.ROCK, PokemonType.FLYING, 2.0);
        put(chart, PokemonType.ROCK, PokemonType.BUG, 2.0);
        put(chart, PokemonType.ROCK, PokemonType.FIGHTING, 0.5);
        put(chart, PokemonType.ROCK, PokemonType.GROUND, 0.5);
        put(chart, PokemonType.ROCK, PokemonType.STEEL, 0.5);

        put(chart, PokemonType.GHOST, PokemonType.PSYCHIC, 2.0);
        put(chart, PokemonType.GHOST, PokemonType.GHOST, 2.0);
        put(chart, PokemonType.GHOST, PokemonType.DARK, 0.5);
        put(chart, PokemonType.GHOST, PokemonType.NORMAL, 0.0);

        put(chart, PokemonType.DRAGON, PokemonType.DRAGON, 2.0);
        put(chart, PokemonType.DRAGON, PokemonType.STEEL, 0.5);
        put(chart, PokemonType.DRAGON, PokemonType.FAIRY, 0.0);

        put(chart, PokemonType.DARK, PokemonType.PSYCHIC, 2.0);
        put(chart, PokemonType.DARK, PokemonType.GHOST, 2.0);
        put(chart, PokemonType.DARK, PokemonType.FIGHTING, 0.5);
        put(chart, PokemonType.DARK, PokemonType.DARK, 0.5);
        put(chart, PokemonType.DARK, PokemonType.FAIRY, 0.5);

        put(chart, PokemonType.STEEL, PokemonType.ICE, 2.0);
        put(chart, PokemonType.STEEL, PokemonType.ROCK, 2.0);
        put(chart, PokemonType.STEEL, PokemonType.FAIRY, 2.0);
        put(chart, PokemonType.STEEL, PokemonType.FIRE, 0.5);
        put(chart, PokemonType.STEEL, PokemonType.WATER, 0.5);
        put(chart, PokemonType.STEEL, PokemonType.ELECTRIC, 0.5);
        put(chart, PokemonType.STEEL, PokemonType.STEEL, 0.5);

        put(chart, PokemonType.FAIRY, PokemonType.FIGHTING, 2.0);
        put(chart, PokemonType.FAIRY, PokemonType.DRAGON, 2.0);
        put(chart, PokemonType.FAIRY, PokemonType.DARK, 2.0);
        put(chart, PokemonType.FAIRY, PokemonType.FIRE, 0.5);
        put(chart, PokemonType.FAIRY, PokemonType.POISON, 0.5);
        put(chart, PokemonType.FAIRY, PokemonType.STEEL, 0.5);

        return chart;
    }

    private static void put(Map<PokemonType, Map<PokemonType, Double>> chart,
                            PokemonType attackType,
                            PokemonType defenseType,
                            double multiplier) {
        chart.computeIfAbsent(attackType, type -> new EnumMap<>(PokemonType.class))
                .put(defenseType, multiplier);
    }
}
