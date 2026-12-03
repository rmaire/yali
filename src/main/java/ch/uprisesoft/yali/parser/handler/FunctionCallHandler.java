package ch.uprisesoft.yali.parser.handler;

import ch.uprisesoft.yali.ast.node.Call;
import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.exception.TokenTypeException;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.parser.ParserChain;
import ch.uprisesoft.yali.parser.Context;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class FunctionCallHandler extends ParserHandler {

    @Override
    public Node handle(Context context, Interpreter interpreter) {
        if (!context.peek().type().equals(TokenType.SYMBOL)
                || !interpreter.env().defined(context.peek().getLexeme().toLowerCase())) {
            return pass(context, interpreter);
        }

        String name = context.peek().getLexeme();
        int arity = interpreter.env().procedure(name).getArity();
        context.advance();

        Call call = new Call(name);
        call.setPosInSource(context.peek().getLine(), context.peek().getPos());

        ParserChain chain = new ParserChain(interpreter);
        if (context.inParens()) {
            while (!context.check(TokenType.RIGHT_PAREN)) {
                if (context.isAtEnd()) {
                    throw new TokenTypeException(TokenType.RIGHT_PAREN, TokenType.EOF);
                }
                call.addChild(chain.parse(context));
            }
        } else {
            for (int i = 0; i < arity; i++) {
                call.addChild(chain.parse(context));
            }
        }

        return call;
    }
}
