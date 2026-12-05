package ru.mirea.config;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.antlr.v4.runtime.ParserRuleContext;
import ru.mirea.config.grammar.ConfigBaseVisitor;
import ru.mirea.config.grammar.ConfigParser;

/** Посетитель дерева ANTLR: вложенные значения и константы времени трансляции. */
public final class Evaluator extends ConfigBaseVisitor<Object> {
    private final Map<String, Object> constants = new LinkedHashMap<>();

    /** Объявления исполняются слева направо, результат документа — последнее значение. */
    @Override
    public Object visitDocument(ConfigParser.DocumentContext context) {
        for (var declaration : context.declaration()) { visit(declaration); }
        return visit(context.value());
    }

    /** Запретить переопределение константы и вычислить её значение. */
    @Override
    public Object visitDeclaration(ConfigParser.DeclarationContext context) {
        String name = context.NAME().getText();
        if (constants.containsKey(name)) { throw error(context, "Повторная константа: " + name); }
        constants.put(name, visit(context.value()));
        return null;
    }

    /** Диспетчеризация разрешённых значений языка. */
    @Override
    public Object visitValue(ConfigParser.ValueContext context) {
        if (context.OCTAL() != null) { return octal(context.OCTAL().getText()); }
        return visit(context.getChild(0));
    }

    /** Массив сохраняет порядок и допускает произвольную вложенность. */
    @Override
    public Object visitArray(ConfigParser.ArrayContext context) {
        List<Object> result = new ArrayList<>();
        for (var value : context.value()) { result.add(visit(value)); }
        return List.copyOf(result);
    }

    /** Словарь сохраняет порядок полей; повторные ключи являются ошибкой. */
    @Override
    public Object visitDictionary(ConfigParser.DictionaryContext context) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (var entry : context.entry()) {
            String name = entry.NAME().getText();
            if (result.containsKey(name)) { throw error(entry, "Повторный ключ: " + name); }
            result.put(name, visit(entry.value()));
        }
        return Collections.unmodifiableMap(result);
    }

    /** Выражение заменяется своим значением, включая массив или словарь. */
    @Override
    public Object visitExpansion(ConfigParser.ExpansionContext context) {
        return visit(context.expression());
    }

    /** Сложение и вычитание имеют одинаковый приоритет и левую ассоциативность. */
    @Override
    public Object visitExpression(ConfigParser.ExpressionContext context) {
        Object result = visit(context.atom(0));
        for (int i = 0; i < context.operators.size(); i++) {
            BigDecimal left = numeric(result, context);
            BigDecimal right = numeric(visit(context.atom(i + 1)), context);
            result = context.operators.get(i).getText().equals("+")
                    ? left.add(right) : left.subtract(right);
        }
        return result;
    }

    /** Числа, ссылка, функция, скобки и вложенные контейнеры в выражении. */
    @Override
    public Object visitAtom(ConfigParser.AtomContext context) {
        if (context.atom() != null) { return numeric(visit(context.atom()), context).negate(); }
        if (context.OCTAL() != null) { return octal(context.OCTAL().getText()); }
        if (context.DECIMAL() != null) { return new BigDecimal(context.DECIMAL().getText()); }
        if (context.NAME() != null) { return constant(context.NAME().getText(), context); }
        if (context.function() != null) { return visit(context.function()); }
        if (context.expression() != null) { return visit(context.expression()); }
        if (context.array() != null) { return visit(context.array()); }
        if (context.dictionary() != null) { return visit(context.dictionary()); }
        return visit(context.expansion());
    }

    /** sqrt для неотрицательного числа, sort для числового массива. */
    @Override
    public Object visitFunction(ConfigParser.FunctionContext context) {
        Object argument = visit(context.expression());
        if (context.getChild(0).getText().equals("sort")) { return sorted(argument, context); }
        BigDecimal value = numeric(argument, context);
        if (value.signum() < 0) { throw error(context, "sqrt: отрицательный аргумент"); }
        return value.sqrt(java.math.MathContext.DECIMAL128);
    }

    private Object constant(String name, ParserRuleContext context) {
        if (!constants.containsKey(name)) { throw error(context, "Неизвестная константа: " + name); }
        return constants.get(name);
    }

    private List<BigDecimal> sorted(Object value, ParserRuleContext context) {
        if (!(value instanceof List<?> list)) { throw error(context, "sort: требуется массив чисел"); }
        List<BigDecimal> result = new ArrayList<>();
        for (Object element : list) { result.add(numeric(element, context)); }
        result.sort(BigDecimal::compareTo);
        return List.copyOf(result);
    }

    private BigDecimal numeric(Object value, ParserRuleContext context) {
        if (value instanceof BigDecimal number) { return number; }
        throw error(context, "Ожидалось число");
    }

    private BigDecimal octal(String text) { return new BigDecimal(new BigInteger(text.substring(2), 8)); }

    private IllegalArgumentException error(ParserRuleContext context, String message) {
        return new IllegalArgumentException("Строка " + context.start.getLine() + ", колонка "
                + (context.start.getCharPositionInLine() + 1) + ": " + message);
    }
}
