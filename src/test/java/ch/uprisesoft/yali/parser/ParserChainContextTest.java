package ch.uprisesoft.yali.parser;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.ast.node.NodeType;
import ch.uprisesoft.yali.helper.ObjectMother;
import ch.uprisesoft.yali.lexer.Lexer;
import ch.uprisesoft.yali.lexer.Token;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.runtime.interpreter.UnthreadedInterpreter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

public class ParserChainContextTest {

    private UnthreadedInterpreter interpreter;

    @BeforeEach
    void setUp() {
        interpreter = new ObjectMother().getInterpreter();
    }

    @Test
    void contextTracksTokensCursorAndParentheses() {
        Context context = new Context();
        List<Token> tokens = new Lexer().scan("5 + 3");
        context.tokens(tokens);
        context.source("5 + 3");
        context.inParens(true);

        assertThat(context.peek().getLexeme(), is("5"));
        assertThat(context.check(TokenType.NUMBER), is(true));
        assertThat(context.match(TokenType.NUMBER), is(true));
        assertThat(context.previous().getLexeme(), is("5"));
        assertThat(context.check(TokenType.PLUS), is(true));
        assertThat(context.advance().getLexeme(), is("+"));
        assertThat(context.source(), is("5 + 3"));
        assertThat(context.inParens(), is(true));

        context.current(0);
        context.inParens(false);
        assertThat(context.current(), is(0));
        assertThat(context.inParens(), is(false));

        context.reset();
        assertThat(context.tokens().size(), is(0));
        assertThat(context.source(), is(""));
        assertThat(context.current(), is(0));
        assertThat(context.inParens(), is(false));
    }

    @Test
    void chainParsesArithmeticExpressions() {
        Parser parser = new Parser(interpreter);
        Node result = parser.read("5 + (3 * 2)");

        assertThat(result.type(), is(NodeType.LIST));
        assertThat(result.getChildren().size(), is(1));
        assertThat(result.getChildren().get(0).type(), is(NodeType.PROCCALL));
        assertThat(result.getChildren().get(0).toProcedureCall().getName(), is("add"));

        Node evaluated = interpreter.run(result);
        assertThat(evaluated.type(), is(NodeType.INTEGER));
        assertThat(evaluated.toIntegerWord().getInteger(), is(11));
    }

    @Test
    void chainParsesNestedListsAndWords() {
        Parser parser = new Parser(interpreter);
        Node result = parser.read("[1 [two three] true]");

        assertThat(result.type(), is(NodeType.LIST));
        assertThat(result.getChildren().get(0).type(), is(NodeType.LIST));
        assertThat(result.getChildren().get(0).toList().getChildren().size(), is(3));
    }
}
