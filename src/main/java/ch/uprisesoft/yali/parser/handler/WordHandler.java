package ch.uprisesoft.yali.parser.handler;

import ch.uprisesoft.yali.ast.node.Call;
import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.ast.node.word.BooleanWord;
import ch.uprisesoft.yali.ast.node.word.FloatWord;
import ch.uprisesoft.yali.ast.node.word.IntegerWord;
import ch.uprisesoft.yali.ast.node.word.NilWord;
import ch.uprisesoft.yali.ast.node.word.QuotedWord;
import ch.uprisesoft.yali.ast.node.word.SymbolWord;
import ch.uprisesoft.yali.lexer.Token;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.parser.ParserChain;
import ch.uprisesoft.yali.parser.Context;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class WordHandler extends ParserHandler {

    private final ParserChain chain;
    private final ParserHandler listHandler;

    public WordHandler(ParserChain chain, ParserHandler listHandler) {
        this.chain = chain;
        this.listHandler = listHandler;
    }

    @Override
    public Node handle(Context context, Interpreter interpreter) {
        Node node = Node.none();

        if (context.match(TokenType.FALSE)) {
            node = new BooleanWord(false);
            node.token(context.previous());
        } else if (context.match(TokenType.TRUE)) {
            node = new BooleanWord(true);
            node.token(context.previous());
        } else if (context.match(TokenType.NIL)) {
            node = new NilWord();
            node.token(context.previous());
        } else if (context.match(TokenType.NUMBER)) {
            Token token = context.previous();
            if (token.getLexeme().contains(".")) {
                node = new FloatWord(Double.parseDouble(token.getLexeme()));
            } else {
                node = new IntegerWord(Integer.parseInt(token.getLexeme()));
            }
            node.token(token);
        } else if (context.match(TokenType.SYMBOL)) {
            node = new SymbolWord(context.previous().getLexeme());
            node.token(context.previous());
        } else if (context.match(TokenType.QUOTE)) {
            node = new QuotedWord(context.previous().getLexeme().substring(1));
            node.token(context.previous());
        } else if (context.match(TokenType.REFERENCE)) {
            node = new Call("thing");
            SymbolWord symbol = new SymbolWord(context.previous().getLexeme().substring(1));
            symbol.token(context.previous());
            node.addChild(symbol);
            node.token(context.previous());
        } else if (context.check(TokenType.LEFT_BRACKET)) {
            node = listHandler.handle(context, interpreter);
        } else if (context.match(TokenType.LEFT_PAREN)) {
            context.inParens(true);
            node = chain.parse(context);
            node.setPosInSource(context.previous().getLine(), context.previous().getPos());
            context.consume(TokenType.RIGHT_PAREN);
            context.inParens(false);
        }

        return node;
    }
}
