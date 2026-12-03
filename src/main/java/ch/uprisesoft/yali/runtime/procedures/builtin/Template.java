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

import ch.uprisesoft.yali.ast.node.*;
import ch.uprisesoft.yali.exception.NodeTypeException;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;
import java.util.ArrayList;
import java.util.Optional;

import ch.uprisesoft.yali.runtime.procedures.ProcedureProvider;

/**
 *
 * @author uprisesoft@gmail.com
 */
public class Template implements ProcedureProvider {

    private Node mapTemplate = Node.none();
    private final java.util.List<Node> mapResults = new ArrayList<>();
    private java.util.List<Node> mapValues = new ArrayList<>();
    private boolean mapIsList = false;
    private boolean mapRunning = false;

    public Optional<Node> map(Interpreter interpreter, java.util.List<Node> args) {
        if (interpreter.env().peek().thingable("__last_map_result__")) {
            Node res = interpreter.env().peek().thing("__last_map_result__");
            mapResults.add(res);
            interpreter.env().peek().unmake("__last_map_result__");
        }

        if (mapRunning && mapValues.isEmpty()) {
            mapRunning = false;
            return Optional.of(mapResult(interpreter));
        }

        if (!mapRunning) {
            mapResults.clear();
            if (args.get(0).type().equals(NodeType.LIST)) {
                mapTemplate = args.get(0).toList();
            } else {
                throw new NodeTypeException(args.get(0), args.get(0).type(), NodeType.LIST);
            }

            if (args.get(1).type().equals(NodeType.LIST)) {
                mapValues = new ArrayList<>(args.get(1).toList().getChildren());
                mapIsList = true;
            } else if (args.get(1).type().equals(NodeType.QUOTE)) {
                mapValues = new ArrayList<>();
                String valueChars = args.get(1).toQuotedWord().getQuote();
                for (int i = 0; i < valueChars.length(); i++) {
                    mapValues.add(Node.symbol(String.valueOf(valueChars.charAt(i))));
                }
                mapIsList = false;
            } else {
                throw new NodeTypeException(args.get(1), args.get(1).type(), NodeType.LIST, NodeType.QUOTE);
            }
            mapRunning = true;
        }

        Node val = mapValues.remove(0);
        java.util.List<Node> realizedValues = new ArrayList<>();
        for (Node n : mapTemplate.getChildren()) {
            if (n.type().equals(NodeType.SYMBOL) && n.toSymbolWord().getSymbol().equals("?")) {
                realizedValues.add(val);
            } else {
                realizedValues.add(n);
            }
        }

        String realizedString = Node.list(realizedValues).toString().substring(1, Node.list(realizedValues).toString().length() - 1);
        Call c = interpreter.read("make \"__last_map_result__ " + realizedString).getChildren().get(0).toProcedureCall();
        interpreter.schedule(c);

        return Optional.empty();
    }

    private Node mapResult(Interpreter it) {
        if (mapIsList) {
            return Node.list(mapResults);
        } else {
            StringBuilder result = new StringBuilder();

            for (Node r : mapResults) {
                result.append(r.toString());
            }
            it.output(Node.quote(result.toString()));
            return Node.quote(result.toString());
        }
    }

    private Node filterTemplate = Node.none();
    private final java.util.List<Node> filterResults = new ArrayList<>();
    private java.util.List<Node> filterValues = new ArrayList<>();
    private boolean filterIsList = false;
    private boolean filterRunning = false;

    public Optional<Node> filter(Interpreter interpreter, java.util.List<Node> args) {
        if (interpreter.env().peek().thingable("__last_filter_result__")) {
            Node res = interpreter.env().peek().thing("__last_filter_result__");
            if (res.type().equals(NodeType.BOOLEAN) && res.toBooleanWord().getBoolean() == true) {
                filterResults.add(filterValues.get(0));
            }
            filterValues.remove(0);
            interpreter.env().peek().unmake("__last_filter_result__");
        }

        if (filterRunning && filterValues.isEmpty()) {
            filterRunning = false;
            return Optional.ofNullable(filterResult(interpreter));
        }

        if (!filterRunning) {
            filterResults.clear();
            if (args.get(0).type().equals(NodeType.LIST)) {
                filterTemplate = args.get(0).toList();
            } else {
                throw new NodeTypeException(args.get(0), args.get(0).type(), NodeType.LIST);
            }

            if (args.get(1).type().equals(NodeType.LIST)) {
                filterValues = new ArrayList<>(args.get(1).toList().getChildren());
                filterIsList = true;
            } else if (args.get(1).type().equals(NodeType.QUOTE)) {
                filterValues = new ArrayList<>();
                String valueChars = args.get(1).toQuotedWord().getQuote();
                for (int i = 0; i < valueChars.length(); i++) {
                    filterValues.add(Node.symbol(String.valueOf(valueChars.charAt(i))));
                }
                filterIsList = false;
            } else {
                throw new NodeTypeException(args.get(1), args.get(1).type(), NodeType.LIST, NodeType.QUOTE);
            }
            filterRunning = true;
        }

        Node val = filterValues.get(0);
        java.util.List<Node> realizedValues = new ArrayList<>();
        for (Node n : filterTemplate.getChildren()) {
            if (n.type().equals(NodeType.SYMBOL) && n.toSymbolWord().getSymbol().equals("?")) {
                realizedValues.add(val);
            } else {
                realizedValues.add(n);
            }
        }

        String realizedString = Node.list(realizedValues).toString().substring(1, Node.list(realizedValues).toString().length() - 1);
        Call c = interpreter.read("make \"__last_filter_result__ " + realizedString).getChildren().get(0).toProcedureCall();
        interpreter.schedule(c);

        return Optional.empty();
    }

    private Node filterResult(Interpreter it) {
        if (filterIsList) {
            return Node.list(filterResults);
        } else {
            StringBuilder result = new StringBuilder();

            for (Node r : filterResults) {
                result.append(r.toString());
            }
            it.output(Node.quote(result.toString()));
            return Node.quote(result.toString());
        }
    }

    private Node findTemplate = Node.none();
    private Node potentialFindResult = Node.nil();
    private java.util.List<Node> findValues = new ArrayList<>();
    private boolean findIsList = false;
    private boolean findRunning = false;

    public Optional<Node> find(Interpreter interpreter, java.util.List<Node> args) {
        if (interpreter.env().peek().thingable("__last_find_result__")) {
            Node res = interpreter.env().peek().thing("__last_find_result__");
            if (res.type().equals(NodeType.BOOLEAN) && res.toBooleanWord().getBoolean() == true) {
                Node val = interpreter.env().peek().thing("__last_find_result__");
                interpreter.env().peek().unmake("__last_find_result__");
                findRunning = false;
                findIsList = false;
                findValues.clear();
                findTemplate = Node.none();
                return Optional.of(potentialFindResult);
            }
            findValues.remove(0);
            interpreter.env().peek().unmake("__last_find_result__");
        }

        if (findRunning && findValues.isEmpty()) {
            findRunning = false;
            return Optional.of(Node.none());
        }

        if (!findRunning) {
            findValues = new ArrayList<>();
            potentialFindResult = Node.nil();
            if (args.get(0).type().equals(NodeType.LIST)) {
                findTemplate = args.get(0).toList();
            } else {
                throw new NodeTypeException(args.get(0), args.get(0).type(), NodeType.LIST);
            }

            if (args.get(1).type().equals(NodeType.LIST)) {
                findValues = new ArrayList<>(args.get(1).toList().getChildren());
                findIsList = true;
            } else if (args.get(1).type().equals(NodeType.QUOTE)) {
                String valueChars = args.get(1).toQuotedWord().getQuote();
                for (int i = 0; i < valueChars.length(); i++) {
                    findValues.add(
                            Node.symbol(
                                    String.valueOf(valueChars.charAt(i))
                            )
                    );
                }
                findIsList = false;
            } else {
                throw new NodeTypeException(args.get(1), args.get(1).type(), NodeType.LIST, NodeType.QUOTE);
            }
            findRunning = true;
        }

        Node val = findValues.get(0);
        java.util.List<Node> realizedValues = new ArrayList<>();
        for (Node n : findTemplate.getChildren()) {
            if (n.type().equals(NodeType.SYMBOL) && n.toSymbolWord().getSymbol().equals("?")) {
                potentialFindResult = val;
                realizedValues.add(val);
            } else {
                realizedValues.add(n);
            }
        }

        String realizedString = Node.list(realizedValues).toString().substring(1, Node.list(realizedValues).toString().length() - 1);
        Call c = interpreter.read("make \"__last_find_result__ " + realizedString).getChildren().get(0).toProcedureCall();
        interpreter.schedule(c);

        return Optional.empty();
    }

    @Override
    public Interpreter registerProcedures(Interpreter it) {

        it.env().define(new Procedure("map", this::map, "__template__", "__values__").macro());
        it.env().define(new Procedure("filter", this::filter, "__template__", "__values__").macro());
        it.env().define(new Procedure("find", this::find, "__template__", "__values__").macro());

        return it;
    }
}
