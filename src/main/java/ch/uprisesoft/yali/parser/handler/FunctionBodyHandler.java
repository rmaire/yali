package ch.uprisesoft.yali.parser.handler;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.ast.node.Procedure;
import ch.uprisesoft.yali.exception.TokenTypeException;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.parser.ParserChain;
import ch.uprisesoft.yali.parser.Context;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class FunctionBodyHandler extends ParserHandler {

    @Override
    public Node handle(Context context, Interpreter interpreter) {
        if (!context.match(TokenType.TO)) {
            return pass(context, interpreter);
        }

        Procedure fun = (Procedure) interpreter.env().procedure(
                context.consume(TokenType.SYMBOL).getLexeme());

        while (!context.check(TokenType.NEWLINE)) {
            context.advance();
        }
        context.advance();

        ParserChain chain = new ParserChain(interpreter);
        while (!context.check(TokenType.END)) {
            fun.addChild(chain.parse(context));

            if (context.peek().type().equals(TokenType.EOF)) {
                throw new TokenTypeException(TokenType.END, TokenType.EOF);
            }

            context.advance();
        }
        context.consume(TokenType.END);

        fun.setSource(context.previous().getLexeme());
        context.match(TokenType.NEWLINE);
        interpreter.env().define(fun);
        return fun;
    }
}
