/* 
 * Copyright 2020 Uprise Software.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ch.uprisesoft.yali.parser;

import ch.uprisesoft.yali.ast.node.*;
import ch.uprisesoft.yali.lexer.Token;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.lexer.Lexer;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;

public class Parser {


    private final Context context;
    private final ParserChain chain;
    private final Interpreter it;

    public Parser(Interpreter functions) {
        this.it = functions;
        this.context = new Context();
        this.chain = new ParserChain(it);
    }

    public Interpreter getFunctions() {
        return it;
    }
    
    public Node read(String source) {
        context.source(source);
        context.tokens(new Lexer().scan(source));

        return read();
    }
    
    public Node read(ch.uprisesoft.yali.ast.node.List list) {
        String source = list.source().substring(1, list.source().length()-1);

        return read(source);
    }

    private Node read() {
        parseFunctionHeaders();
        parseFunctionAliases();

        Node program = new List();
        while (!context.isAtEnd()) {
            Node expression = chain.parse(context);
            if (!expression.type().equals(NodeType.NONE) && !expression.type().equals(NodeType.PROCEDURE)) {
                program.addChild(expression);
            }
        }
        return program;
    }

    private void parseFunctionHeaders() {
        while (!context.isAtEnd()) {
            if (context.match(TokenType.TO)) {

                Token defStartToken = context.previous();
                Procedure fun = new Procedure(context.consume(TokenType.SYMBOL).getLexeme());
                java.util.List<String> args = new java.util.ArrayList<>();
                while (!context.check(TokenType.NEWLINE)) {
                    args.add(context.consume(TokenType.REFERENCE).getLexeme().substring(1));
                }
                fun.setArgs(args);
                context.advance();

                fun.setPosInSource(defStartToken.getLine(), defStartToken.getPos());
                it.env().define(fun);
            }
            context.advance();
        }
        context.current(0);
    }

    private void parseFunctionAliases() {
        while (!context.isAtEnd()) {
            if (context.match(TokenType.SYMBOL) && context.previous().getLexeme().equalsIgnoreCase("alias")) {

                String original = context.consume(TokenType.QUOTE).getLexeme().substring(1);
                String alias = context.consume(TokenType.QUOTE).getLexeme().substring(1);

                it.env().alias(original, alias);

                context.advance();
            }
            context.advance();
        }
        context.current(0);
    }
}
