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

import ch.uprisesoft.yali.lexer.Token;
import ch.uprisesoft.yali.lexer.TokenType;
import ch.uprisesoft.yali.exception.TokenTypeException;

import java.util.ArrayList;
import java.util.List;

public class Context {

    private List<Token> tokens = new ArrayList<>();
    private String source = "";
    private int current = 0;
    private boolean inParens = false;

    public Context() {
    }

    public List<Token> tokens() {
        return tokens;
    }

    public void tokens(List<Token> tokens) {
        this.tokens = tokens;
        this.current = 0;
    }

    public String source() {
        return source;
    }

    public void source(String source) {
        this.source = source;
    }

    public int current() {
        return current;
    }

    public void current(int current) {
        this.current = current;
    }

    public boolean inParens() {
        return inParens;
    }

    public void inParens(boolean inParens) {
        this.inParens = inParens;
    }

    public void reset() {
        tokens = new ArrayList<>();
        source = "";
        current = 0;
        inParens = false;
    }

    public boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    public boolean check(TokenType type) {
        return !isAtEnd() && peek().type() == type;
    }

    public Token advance() {
        if (!isAtEnd()) {
            current++;
        }
        return previous();
    }

    public boolean isAtEnd() {
        return peek().type() == TokenType.EOF;
    }

    public Token peek() {
        return tokens.get(current);
    }

    public Token previous() {
        return tokens.get(current - 1);
    }

    public Token consume(TokenType type) throws TokenTypeException {
        if (check(type)) {
            return advance();
        }
        throw new TokenTypeException(type, peek().type());
    }
}
