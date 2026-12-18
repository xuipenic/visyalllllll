package ru.xuipenic.minevisuals;

import java.util.List;

public final class KaraokeLyrics {
    private record Line(double time, String text) {}
    private static final List<Line> LINES = List.of(
        new Line(0.0, "6-7"),
        new Line(3.0, "6-7, 6-7 (Yeah)"),
        new Line(5.0, "6-7, 6-7, uh-uh"),
        new Line(7.0, "6-7, 6-7 (Yeah)"),
        new Line(9.0, "6-7, 6-7, uh-uh"),
        new Line(11.0, "6-7, 6-7 (Yeah)"),
        new Line(13.0, "6-7, 6-7, uh-uh"),
        new Line(15.0, "6-7, 6-7 (Yeah)"),
        new Line(17.0, "6-7, 6-7"),
        new Line(20.0, "— Hello, girl"),
        new Line(22.0, "— Hi"),
        new Line(23.5, "— What's your name?"),
        new Line(26.0, "— My name is Poli"),
        new Line(29.0, "— Oh, goddamn"),
        new Line(31.0, "What's your number?"),
        new Line(33.0, "— Oh, my number?"),
        new Line(35.0, "— Yes"),
        new Line(36.5, "— 6-7"),
        new Line(38.0, "— Stop. 6-7?"),
        new Line(40.0, "— Yeah"),
        new Line(42.0, "6-7, 6-7 (Yeah)"),
        new Line(44.0, "6-7, 6-7, uh-uh"),
        new Line(46.0, "6-7, 6-7 (Yeah)"),
        new Line(48.0, "6-7, 6-7, uh-uh"),
        new Line(50.0, "6-7, 6-7 (Yeah)"),
        new Line(52.0, "6-7, 6-7"),
        new Line(55.0, "Te-te-te-tell me every day-day, will you be mine?"),
        new Line(60.0, "Maybe on Saturday"),
        new Line(63.0, "E-even after nine"),
        new Line(67.0, "Tell me, tell me every day-day, I don't need eleven"),
        new Line(74.0, "Remember, baby, only 6-7, yeah")
    );

    private KaraokeLyrics() {}

    public static String currentLine(double seconds) {
        String current = "";
        for (Line line : LINES) {
            if (seconds < line.time()) break;
            current = line.text();
        }
        return current;
    }

    public static String nextLine(double seconds) {
        for (Line line : LINES) if (seconds < line.time()) return line.text();
        return "";
    }
}
