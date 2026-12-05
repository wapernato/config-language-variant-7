package ru.mirea.config;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

/** Немедленная остановка при лексической или синтаксической ошибке ANTLR. */
public final class Diagnostic extends BaseErrorListener {
    /** Выдать сообщение с физической строкой и колонкой, начиная с 1. */
    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
            int line, int column, String message, RecognitionException cause) {
        throw new IllegalArgumentException("Строка " + line + ", колонка "
                + (column + 1) + ": " + message);
    }
}
