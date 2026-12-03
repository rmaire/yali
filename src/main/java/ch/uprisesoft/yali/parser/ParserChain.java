package ch.uprisesoft.yali.parser;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.parser.handler.*;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class ParserChain {

    private final ParserHandler head;
    private final Interpreter interpreter;

    public ParserChain(Interpreter interpreter) {
        this.interpreter = interpreter;
        ExpressionHandler expression = new ExpressionHandler();
        FunctionBodyHandler functionBody = new FunctionBodyHandler();
        FunctionCallHandler functionCall = new FunctionCallHandler();
        EqualityHandler equality = new EqualityHandler();
        ComparisonHandler comparison = new ComparisonHandler();
        TermHandler term = new TermHandler();
        FactorHandler factor = new FactorHandler();
        ListHandler list = new ListHandler();
        WordHandler word = new WordHandler(this, list);

        expression.setNext(functionBody);
        functionBody.setNext(functionCall);
        functionCall.setNext(equality);
        equality.setNext(comparison);
        comparison.setNext(term);
        term.setNext(factor);
        factor.setNext(word);
        word.setNext(list);
        head = expression;
    }

    public Node parse(Context context) {
        return head.handle(context, interpreter);
    }
}
