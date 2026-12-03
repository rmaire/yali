package ch.uprisesoft.yali.runtime.functions.builtin;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.ast.node.NodeType;
import ch.uprisesoft.yali.exception.NodeTypeException;
import ch.uprisesoft.yali.helper.ObjectMother;
import ch.uprisesoft.yali.runtime.interpreter.UnthreadedInterpreter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ArithmeticDataPrimitiveTest {

    private UnthreadedInterpreter interpreter;

    @BeforeEach
    void setUp() {
        interpreter = new ObjectMother().getInterpreter();
    }

    @Test
    void arithmeticPrimitivesMixIntegerAndFloatNumbers() {
        assertThat(run("7 + 5").toIntegerWord().getInteger(), is(12));
        assertThat(run("7 - 5").toIntegerWord().getInteger(), is(2));
        assertThat(run("7 * 5").toIntegerWord().getInteger(), is(35));
        assertThat(run("7 / 2").toIntegerWord().getInteger(), is(3));
        assertThat(run("7.5 + 2").toFloatWord().getFloat(), is(9.5));
        assertThat(run("mod 7 4").toIntegerWord().getInteger(), is(3));
        assertThat(run("integer 7.9").toIntegerWord().getInteger(), is(7));
        assertThat(run("round 7.6").toIntegerWord().getInteger(), is(8));
    }

    @Test
    void arithmeticPrimitivesRejectNonNumbers() {
        assertThrows(NodeTypeException.class, () -> run("integer \"text"));
        assertThrows(NodeTypeException.class, () -> run("round true"));
        assertThrows(NodeTypeException.class, () -> run("mod 7.5 2"));
    }

    @Test
    void dataSelectorsPredicatesAndMutators() {
        assertThat(run("first [a b c]").toSymbolWord().getSymbol(), is("a"));
        assertThat(run("last [a b c]").toSymbolWord().getSymbol(), is("c"));
        assertThat(run("item 2 [a b c]").toSymbolWord().getSymbol(), is("b"));
        assertThat(run("count [a b c]").toIntegerWord().getInteger(), is(3));
        assertThat(run("empty? []").toBooleanWord().getBoolean(), is(true));
        assertThat(run("word? \"abc").toBooleanWord().getBoolean(), is(true));
        assertThat(run("list? [a b]").toBooleanWord().getBoolean(), is(true));
        assertThat(run("number? 42").toBooleanWord().getBoolean(), is(true));
        assertThat(run("member? b [a b c]").toBooleanWord().getBoolean(), is(true));

        Node changed = run("setitem 2 [a b c] z");
        assertThat(changed.type(), is(NodeType.LIST));
        assertThat(changed.toList().getChildren().get(1).toString(), is("z"));
    }

    @Test
    void constructorsAndQueriesHandleListsAndWords() {
        assertThat(run("fput a [b c]").toString(), is("[a b c]"));
        assertThat(run("lput c [a b]").toString(), is("[a b c]"));
        assertThat(run("lowercase \"AbC").toQuotedWord().getQuote(), is("abc"));
        assertThat(run("uppercase \"AbC").toQuotedWord().getQuote(), is("ABC"));
        assertThat(run("reverse [a b c]").toString(), is("[c b a]"));
    }

    private Node run(String source) {
        return interpreter.run(interpreter.read(source));
    }
}
