package com.pokemon.pokedex.repository;

import com.pokemon.pokedex.domain.Pokemon;
import com.pokemon.pokedex.domain.QPokemon;
import com.pokemon.pokedex.repository.search.PokemonSearchCondition;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Order;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.PathBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@RequiredArgsConstructor
public class PokemonRepositoryImpl implements PokemonRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<Pokemon> search(PokemonSearchCondition condition, Pageable pageable) {
        QPokemon pokemon = QPokemon.pokemon;

        BooleanBuilder predicate = new BooleanBuilder();
        if (StringUtils.hasText(condition.getName())) {
            predicate.and(pokemon.name.containsIgnoreCase(condition.getName()));
        }
        if (condition.getMinHp() != null) {
            predicate.and(pokemon.hp.goe(condition.getMinHp()));
        }
        if (condition.getMaxHp() != null) {
            predicate.and(pokemon.hp.loe(condition.getMaxHp()));
        }
        if (condition.getGeneration() != null) {
            predicate.and(pokemon.generation.eq(condition.getGeneration()));
        }
        if (condition.getTypes() != null && !condition.getTypes().isEmpty()) {
            BooleanBuilder typePredicate = new BooleanBuilder();
            condition.getTypes().stream()
                    .filter(Objects::nonNull)
                    .forEach(type ->
                    typePredicate.or(pokemon.type1.eq(type).or(pokemon.type2.eq(type))));
            if (typePredicate.hasValue()) {
                predicate.and(typePredicate);
            }
        }

        List<Pokemon> content = queryFactory
                .selectFrom(pokemon)
                .where(predicate)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(getOrderSpecifiers(pageable))
                .fetch();

        Long total = queryFactory
                .select(pokemon.count())
                .from(pokemon)
                .where(predicate)
                .fetchOne();

        return new PageImpl<>(content, pageable, total == null ? 0L : total);
    }

    private OrderSpecifier<?>[] getOrderSpecifiers(Pageable pageable) {
        PathBuilder<Pokemon> pathBuilder = new PathBuilder<>(Pokemon.class, "pokemon");

        if (pageable.getSort().isUnsorted()) {
            return new OrderSpecifier[]{QPokemon.pokemon.number.asc()};
        }

        List<OrderSpecifier<?>> orderSpecifiers = pageable.getSort().stream()
                .map(order -> toOrderSpecifier(order, pathBuilder))
                .toList();

        return orderSpecifiers.toArray(new OrderSpecifier[0]);
    }

    private OrderSpecifier<?> toOrderSpecifier(Sort.Order order, PathBuilder<Pokemon> pathBuilder) {
        Order direction = order.isAscending() ? Order.ASC : Order.DESC;

        return switch (order.getProperty()) {
            case "hp", "attack", "defense", "specialAttack", "specialDefense", "speed", "number", "generation" ->
                    new OrderSpecifier<>(direction, pathBuilder.getNumber(order.getProperty(), Integer.class));
            case "name", "englishName" ->
                    new OrderSpecifier<>(direction, pathBuilder.getString(order.getProperty()));
            default -> QPokemon.pokemon.number.asc();
        };
    }
}
