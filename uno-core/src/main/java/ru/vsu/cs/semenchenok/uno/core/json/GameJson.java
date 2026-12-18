package ru.vsu.cs.semenchenok.uno.core.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import ru.vsu.cs.semenchenok.uno.core.journal.GameJournal;
import ru.vsu.cs.semenchenok.uno.core.json.JsonDtos.GameDto;
import ru.vsu.cs.semenchenok.uno.core.json.JsonDtos.JournalDto;
import ru.vsu.cs.semenchenok.uno.core.model.Game;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Сохранение и загрузка партии и журнала в JSON (Jackson), в строку и в файл.
 */
public final class GameJson {

    private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    private final KindRegistry registry;

    /**
     * @param registry реестр видов карт, которые могут встретиться в данных
     */
    public GameJson(KindRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    public String gameToJson(Game game) {
        return write(GameMapper.toDto(game));
    }

    /**
     * @param json текст снимка
     * @return партия в том же состоянии, включая состояние генератора случайных чисел
     * @throws IllegalArgumentException если JSON некорректен или в нём неизвестный вид карты
     */
    public Game gameFromJson(String json) {
        return GameMapper.fromDto(read(json, GameDto.class), registry);
    }

    public String journalToJson(GameJournal journal) {
        return write(GameMapper.toDto(journal));
    }

    /**
     * @param json текст журнала
     * @return журнал партии
     * @throws IllegalArgumentException если JSON некорректен или в нём неизвестный вид карты
     */
    public GameJournal journalFromJson(String json) {
        return GameMapper.fromDto(read(json, JournalDto.class), registry);
    }

    public void saveGame(Game game, Path file) {
        writeFile(file, gameToJson(game));
    }

    public Game loadGame(Path file) {
        return gameFromJson(readFile(file));
    }

    public void saveJournal(GameJournal journal, Path file) {
        writeFile(file, journalToJson(journal));
    }

    public GameJournal loadJournal(Path file) {
        return journalFromJson(readFile(file));
    }

    private String write(Object dto) {
        try {
            return mapper.writeValueAsString(dto);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Не удалось записать JSON", e);
        }
    }

    private <T> T read(String json, Class<T> type) {
        try {
            return mapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Некорректный JSON: " + e.getOriginalMessage(), e);
        }
    }

    private static void writeFile(Path file, String text) {
        try {
            Files.writeString(file, text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String readFile(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}