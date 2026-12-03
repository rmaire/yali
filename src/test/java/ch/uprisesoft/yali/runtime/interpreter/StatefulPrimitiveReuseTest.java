package ch.uprisesoft.yali.runtime.interpreter;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.ast.node.NodeType;
import ch.uprisesoft.yali.helper.ObjectMother;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

public class StatefulPrimitiveReuseTest {

    private UnthreadedInterpreter interpreter;
    private List<String> outputs;

    @BeforeEach
    void setUp() {
        outputs = new ArrayList<>();
        interpreter = new ObjectMother().getInterpreter(
                output -> outputs.add(output),
                new ch.uprisesoft.yali.runtime.io.InputGenerator() {
                    @Override
                    public String request() {
                        return "requestedinput";
                    }

                    @Override
                    public String requestLine() {
                        return "requestedinputline";
                    }
                });
    }

    @Test
    void repeatCanBeExecutedMoreThanOnce() {
        run("repeat 2 [print \"one]");
        run("repeat 3 [print \"two]");

        assertThat(outputs, is(java.util.Arrays.asList("one\n", "one\n", "two\n", "two\n", "two\n")));
    }

    @Test
    void runCanBeExecutedMoreThanOnce() {
        run("make \"value 1");
        run("run [make \"value :value + 1]");
        run("run [make \"value :value + 1]");

        assertThat(interpreter.env().thing("value").toIntegerWord().getInteger(), is(3));
    }

    @Test
    void mapCanBeExecutedForASecondInput() {
        Node first = run("map [uppercase ?] \"ab");
        Node second = run("map [equal? ? 2] [1 2]");

        assertThat(first.type(), is(NodeType.QUOTE));
        assertThat(first.toQuotedWord().getQuote(), is("AB"));
        assertThat(second.type(), is(NodeType.LIST));
        assertThat(second.toList().getChildren().size(), is(2));
        assertThat(second.toList().getChildren().get(0).toBooleanWord().getBoolean(), is(false));
        assertThat(second.toList().getChildren().get(1).toBooleanWord().getBoolean(), is(true));
    }

    @Test
    void filterCanBeExecutedForASecondInput() {
        Node first = run("filter [notequal? ? b] \"abcd");
        Node second = run("filter [equal? (mod ? 2) 0] [1 2 3 4]");

        assertThat(first.toQuotedWord().getQuote(), is("acd"));
        assertThat(second.toList().getChildren().size(), is(2));
        assertThat(second.toList().getChildren().get(0).toString(), is("2"));
        assertThat(second.toList().getChildren().get(1).toString(), is("4"));
    }

    @Test
    void findCanBeExecutedForASecondInput() {
        Node first = run("find [equal? ? \"b] \"abcd");
        Node second = run("find [equal? ? 4] [1 2 3 4]");

        assertThat(first.toSymbolWord().getSymbol(), is("b"));
        assertThat(second.toSymbolWord().getSymbol(), is("4"));
    }

    private Node run(String source) {
        return interpreter.run(interpreter.read(source));
    }
}
