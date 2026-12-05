package ru.mirea.config;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import ru.mirea.config.grammar.ConfigLexer;
import ru.mirea.config.grammar.ConfigParser;

/** Фасад: исходный текст -> ANTLR -> вычисление констант -> значение JSON. */
public final class Translator {
    private Translator() { }

    /** Разобрать один документ с новым независимым окружением констант. */
    public static Object translate(String source) {
        ConfigLexer lexer = new ConfigLexer(CharStreams.fromString(source));
        lexer.removeErrorListeners();
        lexer.addErrorListener(new Diagnostic());
        ConfigParser parser = new ConfigParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(new Diagnostic());
        return new Evaluator().visit(parser.document());
    }
}
