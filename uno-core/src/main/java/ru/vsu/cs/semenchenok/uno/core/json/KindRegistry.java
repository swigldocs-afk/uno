package ru.vsu.cs.semenchenok.uno.core.json;

import ru.vsu.cs.semenchenok.uno.core.model.ActionKinds;
import ru.vsu.cs.semenchenok.uno.core.model.CardKind;
import ru.vsu.cs.semenchenok.uno.core.model.NumberKinds;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Реестр видов карт по идентификатору. В JSON вид записывается как {@code id}
 * (эффект-лямбду не записать), а при загрузке берётся отсюда. Новая карта
 * регистрируется одной строкой, существующий код не меняется.
 */
public final class KindRegistry {

    private final Map<String, CardKind> kinds = new LinkedHashMap<>();

    /**
     * @return новый реестр со стандартными видами: числа 0-9, пропуск, разворот, «+2», смена цвета, «+4»
     */
    public static KindRegistry standard() {
        KindRegistry registry = new KindRegistry();
        for (int digit = 0; digit <= 9; digit++) {
            registry.register(NumberKinds.of(digit));
        }
        return registry.register(ActionKinds.SKIP)
                .register(ActionKinds.REVERSE)
                .register(ActionKinds.DRAW_TWO)
                .register(ActionKinds.WILD)
                .register(ActionKinds.WILD_DRAW_FOUR);
    }

    /**
     * @param kind вид карты
     * @return этот же реестр, для цепочки вызовов
     * @throws IllegalArgumentException если под этим идентификатором уже зарегистрирован другой вид
     */
    public KindRegistry register(CardKind kind) {
        Objects.requireNonNull(kind, "kind");
        CardKind existing = kinds.putIfAbsent(kind.id(), kind);
        if (existing != null && existing != kind) {
            throw new IllegalArgumentException("Идентификатор уже занят: " + kind.id());
        }
        return this;
    }

    /**
     * @param id идентификатор вида
     * @return вид карты
     * @throws IllegalArgumentException если такой вид не зарегистрирован
     */
    public CardKind get(String id) {
        CardKind kind = kinds.get(id);
        if (kind == null) {
            throw new IllegalArgumentException("Неизвестный вид карты: " + id);
        }
        return kind;
    }
}