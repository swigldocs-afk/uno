package ru.vsu.cs.semenchenok.uno.cli;

import ru.vsu.cs.semenchenok.uno.core.stats.ParallelSeriesRunner;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Консольное приложение. Режимы:
 * <pre>
 * play [зерно] [human]
 * replay &lt;журнал&gt; [ходов]
 * snapshot &lt;журнал&gt; &lt;ходов&gt; &lt;файл&gt;
 * resume &lt;файл&gt;
 * tournament [партий] [зерно] [потоков]
 * </pre>
 * Без аргументов играют четыре бота с зерном 42. Если первый аргумент число, это режим play.
 */
public final class Main {

    private static final Path DEFAULT_JOURNAL = Path.of("last-game.json");
    private static final String USAGE = """
            Режимы: play [зерно] [human] | replay <журнал> [ходов] | snapshot <журнал> <ходов> <файл>
                    | resume <файл> | tournament [партий] [зерно] [потоков]""";

    private Main() {
    }

    public static void main(String[] args) {
        try {
            run(args, new BufferedReader(new InputStreamReader(System.in)), System.out);
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException e) {
            System.err.println("Ошибка: " + e.getMessage());
            System.exit(1);
        }
    }

    static void run(String[] args, BufferedReader in, PrintStream out) {
        String mode = "play";
        String[] rest = args;
        if (args.length > 0 && !isNumber(args[0])) {
            mode = args[0];
            rest = Arrays.copyOfRange(args, 1, args.length);
        }
        switch (mode) {
            case "play" -> Commands.play(longArg(rest, 0, 42L),
                    rest.length > 1 && "human".equalsIgnoreCase(rest[1]), in, out, DEFAULT_JOURNAL);
            case "replay" -> {
                requireArgs(rest, 1);
                Commands.replay(Path.of(rest[0]), rest.length > 1 ? Integer.valueOf(rest[1]) : null, out);
            }
            case "snapshot" -> {
                requireArgs(rest, 3);
                Commands.snapshot(Path.of(rest[0]), Integer.parseInt(rest[1]), Path.of(rest[2]), out);
            }
            case "resume" -> {
                requireArgs(rest, 1);
                Commands.resume(Path.of(rest[0]), out);
            }
            case "tournament" -> Commands.tournament((int) longArg(rest, 0, 1000L), longArg(rest, 1, 1L),
                    (int) longArg(rest, 2, ParallelSeriesRunner.defaultThreads()), out);
            default -> throw new IllegalArgumentException("Неизвестный режим: " + mode + "\n" + USAGE);
        }
    }

    private static boolean isNumber(String text) {
        try {
            Long.parseLong(text);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static long longArg(String[] args, int index, long fallback) {
        return args.length > index ? Long.parseLong(args[index]) : fallback;
    }

    private static void requireArgs(String[] args, int count) {
        if (args.length < count) {
            throw new IllegalArgumentException("Не хватает аргументов.\n" + USAGE);
        }
    }
}
