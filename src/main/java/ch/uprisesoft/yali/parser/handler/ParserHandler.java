package ch.uprisesoft.yali.parser.handler;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.parser.Context;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public abstract class ParserHandler {

    private ParserHandler next;

    public ParserHandler setNext(ParserHandler next) {
        this.next = next;
        return next;
    }

    public abstract Node handle(Context context, Interpreter interpreter);

    protected Node pass(Context context, Interpreter interpreter) {
        if (next == null) {
            throw new IllegalStateException("Parser handler chain ended without handling the input");
        }
        return next.handle(context, interpreter);
    }
}
