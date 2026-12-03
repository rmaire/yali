package ch.uprisesoft.yali.parser.handler;

import ch.uprisesoft.yali.ast.node.List;
import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.ast.node.word.SymbolWord;
import ch.uprisesoft.yali.exception.TokenTypeException;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.parser.Context;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class ListHandler extends ParserHandler {

    @Override
    public Node handle(Context context, Interpreter interpreter) {
        if (!context.match(TokenType.LEFT_BRACKET)) {
            return pass(context, interpreter);
        }

        int start = context.previous().getAbsolute();
        List list = new List();
        list.token(context.previous());
        list.setPosInSource(context.previous().getLine(), context.previous().getPos());

        while (!context.check(TokenType.RIGHT_BRACKET) && !context.isAtEnd()) {
            if (context.check(TokenType.LEFT_BRACKET)) {
                List nested = (List) handle(context, interpreter);
                list.addChild(nested);
                list.token(nested.token());
            } else {
                list.addChild(new SymbolWord(context.peek().getLexeme()));
                list.token(context.peek());
                context.advance();
            }
        }

        if (context.isAtEnd()) {
            throw new TokenTypeException(TokenType.RIGHT_BRACKET, TokenType.EOF);
        }

        int end = context.peek().getAbsolute() + 1;
        list.source(context.source().substring(start, end));
        list.token(context.peek());
        context.consume(TokenType.RIGHT_BRACKET);
        return list;
    }
}
