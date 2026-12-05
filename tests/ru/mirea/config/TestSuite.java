package ru.mirea.config;

/** Самостоятельные unit-тесты без -ea; ошибки никогда не игнорируются. */
public final class TestSuite {
    private static int count;
    private TestSuite() { }

    /** Проверить все конструкции и их сочетания. */
    public static void main(String[] args) throws Exception {
        values();
        expressions();
        errors();
        CliTests.run();
        ExampleTests.run();
        System.out.println("PASS: " + count);
    }

    private static void values() {
        equal("0", "0o0");
        equal("63", "0O77");
        equal("8", "0o0010");
        equal("[]", "array()");
        equal("{}", "([])");
        equal("[1,2]", "array(0o1,0o2,)");
        equal("{\"A\":1}", "([A:0o1,])");
        equal("[{},[2],{\"_a9\":[3]}]", "array(([]),array(0o2),([_a9:array(0o3)]))");
        equal("{\"A\":{\"B\":[1,{\"C\":2}]}}", "([A:([B:array(0o1,([C:0o2]))])])");
        equal("10", "\n 0o12 \t\r\n");
        equal("9223372036854775808", "0o1000000000000000000000");
    }

    private static void expressions() {
        equal("9", "def A := 0o10; ^{A + 1}");
        equal("-2", "^{0o1 - 0o3}");
        equal("4", "^{10 - 3 - 3}");
        equal("10", "^{10 - (3 - 3)}");
        equal("-5", "^{-5}");
        equal("9", "^{sqrt(0o121)}");
        equal("0", "^{sqrt(0o0)}");
        equal("[1,2,3]", "^{sort(array(0o3,0o1,0o2))}");
        equal("[]", "^{sort(array())}");
        equal("[-1,0,2,2]", "^{sort(array(^{2},^{-1},0o0,0o2))}");
        equal("[[3,1],[1,3],[3,1]]", "def A := array(0o3,0o1); array(^{A},^{sort(A)},^{A})");
        equal("{\"A\":1}", "def M := ([A:0o1]); ^{M}");
        equal("8", "def A := 0o3; def B := ^{A+1}; ^{B+B}");
        equal("[3,{\"A\":4}]", "array(^{sqrt(0o11)},([A:^{1+3}]))");
        equal("5", "^{^{2+1}+sqrt(4)}");
        check(JsonWriter.write(Translator.translate("^{sqrt(2)}")).startsWith("1.414213562373095"));
    }

    private static void errors() {
        for (String source : new String[]{"", "1", "0o8", "-0o1", "0x10", "array(,)",
                "array(0o1,,0o2)", "([a:0o1])", "([A:0o1,A:0o2])", "([A 0o1])", "([A:0o1]",
                "0o1 0o2", "\"text\"", "# comment\n0o1", "def A := 0o1", "def a := 0o1; 0o1",
                "def A := 0o1; def A := 0o2; ^{A}", "^{Unknown}", "def A := ^{B}; def B := 0o1; ^{A}",
                "def A := ^{A}; ^{A}", "^{sqrt(-1)}", "^{sqrt(array())}", "^{sort(0o1)}",
                "^{sort(array(([])))}", "^{array()+1}", "^{1*2}", "^{1/2}", "^{min(1)}", "^{1+}",
                "array(^{1+2}", "^{sort(array(0o1),0o2)}", "def A := 0o1; A", "def A := 0o1;"}) {
            rejects(source);
        }
        try { Translator.translate("array(\n0o1,\n0o8)"); throw new AssertionError(); }
        catch (IllegalArgumentException error) { check(error.getMessage().contains("Строка 3")); }
        equal("2", "def A := 0o2; ^{A}");
        rejects("^{A}");
    }

    static void equal(String expected, String source) {
        String actual = JsonWriter.write(Translator.translate(source)).replaceAll("\\s", "");
        count++;
        if (!expected.equals(actual)) { throw new AssertionError(source + ": " + expected + " != " + actual); }
    }

    static void check(boolean condition) {
        count++;
        if (!condition) { throw new AssertionError("Check " + count); }
    }

    private static void rejects(String source) {
        count++;
        try { Translator.translate(source); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Accepted invalid source: " + source);
    }
}
