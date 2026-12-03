package ch.uprisesoft.yali.parser.handler;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.parser.Context;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class ExpressionHandler extends ParserHandler {

    @Override
    public Node handle(Context context, Interpreter interpreter) {
        if (context.match(TokenType.NEWLINE)) {
            return Node.none();
        }
        return pass(context, interpreter);
    }
}
