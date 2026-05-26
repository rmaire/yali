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
import ch.uprisesoft.yali.ast.node.Procedure;
import ch.uprisesoft.yali.exception.NodeTypeException;
import ch.uprisesoft.yali.ast.node.NodeType;
import ch.uprisesoft.yali.ast.node.word.FloatWord;
import ch.uprisesoft.yali.ast.node.word.IntegerWord;
import ch.uprisesoft.yali.ast.node.word.Word;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;
import ch.uprisesoft.yali.runtime.procedures.ProcedureProvider;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Optional;

/**
 *
 * @author uprisesoft@gmail.com
 */
public class Arithmetic implements ProcedureProvider {

    private boolean checkArgs(Node node) {
        return !node.type().equals(NodeType.FLOAT) && !node.type().equals(NodeType.INTEGER);
    }

    public Optional<Node> add(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);

        if (checkArgs(left)) {
            throw new NodeTypeException(Node.symbol("+"), left.type(), NodeType.NUMBER);
        }
        if (checkArgs(right)) {
            throw new NodeTypeException(Node.symbol("+"), right.type(), NodeType.NUMBER);
        }

        if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(new IntegerWord(left.getInteger() + right.getInteger()));
        } else if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(new FloatWord(BigDecimal.valueOf(left.getInteger()).add(right.getFloatDecimal())));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(new FloatWord(left.getFloatDecimal().add(BigDecimal.valueOf(right.getInteger()))));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(new FloatWord(left.getFloatDecimal().add(right.getFloatDecimal())));
        }

        return Optional.of(Node.none());
    }

    public Optional<Node> sub(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);

        if (checkArgs(left)) {
            throw new NodeTypeException(Node.symbol("-"), left.type(), NodeType.NUMBER);
        }
        if (checkArgs(right)) {
            throw new NodeTypeException(Node.symbol("-"), right.type(), NodeType.NUMBER);
        }

        if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(new IntegerWord(left.getInteger() - right.getInteger()));
        } else if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(new FloatWord(BigDecimal.valueOf(left.getInteger()).subtract(right.getFloatDecimal())));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(new FloatWord(left.getFloatDecimal().subtract(BigDecimal.valueOf(right.getInteger()))));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(new FloatWord(left.getFloatDecimal().subtract(right.getFloatDecimal())));
        }
        return Optional.of(Node.none());
    }

    public Optional<Node> mul(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);

        if (checkArgs(left)) {
            throw new NodeTypeException(Node.symbol("*"), left.type(), NodeType.NUMBER);
        }
        if (checkArgs(right)) {
            throw new NodeTypeException(Node.symbol("*"), right.type(), NodeType.NUMBER);
        }

        if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(new IntegerWord(left.getInteger() * right.getInteger()));
        } else if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(new FloatWord(BigDecimal.valueOf(left.getInteger()).multiply(right.getFloatDecimal())));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(new FloatWord(left.getFloatDecimal().multiply(BigDecimal.valueOf(right.getInteger()))));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(new FloatWord(left.getFloatDecimal().multiply(right.getFloatDecimal())));
        }
        return Optional.of(Node.none());
    }

    public Optional<Node> div(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);

        if (checkArgs(left)) {
            throw new NodeTypeException(Node.symbol("/"), left.type(), NodeType.NUMBER);
        }
        if (checkArgs(right)) {
            throw new NodeTypeException(Node.symbol("/"), right.type(), NodeType.NUMBER);
        }

        if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(new IntegerWord(left.getInteger() / right.getInteger()));
        } else if (left.type().equals(NodeType.INTEGER) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(new FloatWord(BigDecimal.valueOf(left.getInteger()).divide(right.getFloatDecimal(), MathContext.DECIMAL128)));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.INTEGER)) {
            return Optional.of(new FloatWord(left.getFloatDecimal().divide(BigDecimal.valueOf(right.getInteger()), MathContext.DECIMAL128)));
        } else if (left.type().equals(NodeType.FLOAT) && right.type().equals(NodeType.FLOAT)) {
            return Optional.of(new FloatWord(left.getFloatDecimal().divide(right.getFloatDecimal(), MathContext.DECIMAL128)));
        }
        return Optional.of(Node.none());
    }
    
    public Optional<Node> mod(Interpreter interpreter, java.util.List<Node> args) {
        Word left = (Word) args.get(0);
        Word right = (Word) args.get(1);

        if (!left.type().equals(NodeType.INTEGER)) {
            throw new NodeTypeException(left, left.type(), NodeType.INTEGER);
        }
        if (!right.type().equals(NodeType.INTEGER)) {
            throw new NodeTypeException(right, right.type(), NodeType.NUMBER);
        }

        return Optional.of(new IntegerWord(left.getInteger() % right.getInteger()));
    }
    
    public Optional<Node> integer(Interpreter interpreter, java.util.List<Node> args) {
        Word arg = (Word) args.get(0);

        switch (arg.type()) {
            case INTEGER:
                return Optional.of(arg);
            case FLOAT:
                return Optional.of(Node.integer(arg.toFloatWord().getFloatDecimal().intValue()));
            default:
                throw new NodeTypeException(arg, arg.type(), NodeType.FLOAT, NodeType.INTEGER);
        }
    }
    
    
    public Optional<Node> round(Interpreter interpreter, java.util.List<Node> args) {
        Word arg = (Word) args.get(0);

        switch (arg.type()) {
            case INTEGER:
                return Optional.of(arg);
            case FLOAT:
                return Optional.of(Node.integer((int) Math.round(arg.toFloatWord().getFloatDecimal().doubleValue())));
            default:
                throw new NodeTypeException(arg, arg.type(), NodeType.FLOAT, NodeType.INTEGER);
        }
    }

    @Override
    public Interpreter registerProcedures(Interpreter it) {
        it.env().define(new Procedure("add", this::add, "__fst__", "__snd__"));
        it.env().define(new Procedure("mul", this::mul, "__fst__", "__snd__"));
        it.env().define(new Procedure("sub", this::sub, "__fst__", "__snd__"));
        it.env().define(new Procedure("div", this::div, "__fst__", "__snd__"));
        it.env().define(new Procedure("mod", this::mod, "__fst__", "__snd__"));
        it.env().define(new Procedure("integer", this::integer, "__val__"));
        it.env().define(new Procedure("round", this::round, "__val__"));

        return it;
    }
}
