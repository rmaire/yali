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
package ch.uprisesoft.yali.runtime.procedures.builtin;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.ast.node.NodeType;
import ch.uprisesoft.yali.ast.node.Procedure;
import ch.uprisesoft.yali.ast.node.word.BooleanWord;
import ch.uprisesoft.yali.ast.node.word.Word;
import ch.uprisesoft.yali.exception.NodeTypeException;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;
import ch.uprisesoft.yali.runtime.procedures.ProcedureProvider;

import java.math.BigDecimal;
import java.util.Optional;

/**
 *
 * @author uprisesoft@gmail.com
 */
public class Logic implements ProcedureProvider {

    public Optional<Node> equal(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);

        if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(Word.bool(left.getInteger().equals(right.getInteger())));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(Word.bool(left.getFloatDecimal().compareTo(right.getFloatDecimal()) == 0));
        } else if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(Word.bool(BigDecimal.valueOf(left.getInteger().longValue()).compareTo(right.getFloatDecimal()) == 0));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(Word.bool(left.getFloatDecimal().compareTo(BigDecimal.valueOf(right.getInteger().longValue())) == 0));
        } else if (left.type().equals(NodeType.QUOTE) && right.type().equals(NodeType.QUOTE)) {
            return Optional.of(Word.bool(left.getQuote().equals(right.getQuote())));
        } else if (left.type().equals(NodeType.SYMBOL) && right.type().equals(NodeType.SYMBOL)) {
            return Optional.of(Word.bool(left.getSymbol().equals(right.getSymbol())));
        } else if (left.type().equals(NodeType.BOOLEAN) && right.type().equals(NodeType.BOOLEAN)) {
            return Optional.of(Word.bool(left.getBoolean().equals(right.getBoolean())));
        }

        return Optional.of(Word.bool(Boolean.FALSE));
    }

    public Optional<Node> inequal(Interpreter interpreter, java.util.List<Node> args) {
        Node result = equal(interpreter, args).get();
        if (result.toBooleanWord().getBoolean()) {
            return Optional.of(new BooleanWord(Boolean.FALSE));
        } else {
            return Optional.of(new BooleanWord(Boolean.TRUE));
        }
    }

    public Optional<Node> greater(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);
        
        if(!(left.type().equals(NodeType.FLOAT) || left.type().equals(NodeType.INTEGER))) {
            throw new NodeTypeException(Node.symbol("greater?"), left.type(), NodeType.NUMBER);
        }
        
        if(!(right.type().equals(NodeType.FLOAT) || right.type().equals(NodeType.INTEGER))) {
            throw new NodeTypeException(Node.symbol("greater?"), right.type(), NodeType.NUMBER);
        }

        Word result = Node.bool(Boolean.FALSE);

        if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.INTEGER)) {
            result = Word.bool(left.getInteger() > right.getInteger());
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.FLOAT)) {
            result = Word.bool(left.getFloatDecimal().compareTo(right.getFloatDecimal()) > 0);
        } else if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.FLOAT)) {
            result = Word.bool(BigDecimal.valueOf(left.getInteger().longValue()).compareTo(right.getFloatDecimal()) > 0);
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.INTEGER)) {
            result = Word.bool(left.getFloatDecimal().compareTo(BigDecimal.valueOf(right.getInteger().longValue())) > 0);
        }

        return Optional.of(result);
    }

    public Optional<Node> less(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);

        Word result = Node.bool(Boolean.FALSE);

        if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.INTEGER)) {
            result = Word.bool(left.getInteger() < right.getInteger());
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.FLOAT)) {
            result = Word.bool(left.getFloatDecimal().compareTo(right.getFloatDecimal()) < 0);
        } else if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.FLOAT)) {
            result = Word.bool(BigDecimal.valueOf(left.getInteger().longValue()).compareTo(right.getFloatDecimal()) < 0);
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.INTEGER)) {
            result = Word.bool(left.getFloatDecimal().compareTo(BigDecimal.valueOf(right.getInteger().longValue())) < 0);
        }

        return Optional.of(result);
    }

    public Optional<Node> greaterorequal(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);

        if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(Word.bool(left.getInteger() >= right.getInteger()));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(Word.bool(left.getFloatDecimal().compareTo(right.getFloatDecimal()) >= 0));
        } else if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(Word.bool(BigDecimal.valueOf(left.getInteger().longValue()).compareTo(right.getFloatDecimal()) >= 0));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(Word.bool(left.getFloatDecimal().compareTo(BigDecimal.valueOf(right.getInteger().longValue())) >= 0));
        }

        return Optional.of(Word.bool(Boolean.FALSE));
    }

    public Optional<Node> lessorequal(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);

        if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(Word.bool(left.getInteger() <= right.getInteger()));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(Word.bool(left.getFloatDecimal().compareTo(right.getFloatDecimal()) <= 0));
        } else if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(Word.bool(BigDecimal.valueOf(left.getInteger().longValue()).compareTo(right.getFloatDecimal()) <= 0));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(Word.bool(left.getFloatDecimal().compareTo(BigDecimal.valueOf(right.getInteger().longValue())) <= 0));
        }

        return Optional.of(Word.bool(Boolean.FALSE));
    }

    @Override
    public Interpreter registerProcedures(Interpreter it) {
        it.env().define(new Procedure("equal?", this::equal, "__fst__", "__snd__"));
        it.env().define(new Procedure("notequal?", this::inequal, "__fst__", "__snd__"));
        it.env().define(new Procedure("less?", this::less, "__fst__", "__snd__"));
        it.env().define(new Procedure("greater?", this::greater, "__fst__", "__snd__"));
        it.env().define(new Procedure("greaterequal?", this::greaterorequal, "__fst", "__snd__"));
        it.env().define(new Procedure("lessequal?", this::lessorequal, "__fst__", "__snd__"));

        return it;
    }
}
