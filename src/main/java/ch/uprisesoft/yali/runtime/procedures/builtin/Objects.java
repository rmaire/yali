package ch.uprisesoft.yali.runtime.procedures.builtin;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.ast.node.NodeType;
import ch.uprisesoft.yali.ast.node.Procedure;
import ch.uprisesoft.yali.exception.NodeTypeException;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;
import ch.uprisesoft.yali.runtime.procedures.ProcedureProvider;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Objects implements ProcedureProvider {

    private static final Map<String, Interpreter> OBJECTS = new HashMap<>();

    public Optional<Node> create(Interpreter interpreter, java.util.List<Node> args) {
        String objectName = objectName(args.get(0));
        OBJECTS.put(objectName.toLowerCase(), interpreter.cloneInterpreter());
        return Optional.of(Node.quote(objectName));
    }

    public Optional<Node> disband(Interpreter interpreter, java.util.List<Node> args) {
        String objectName = objectName(args.get(0));
        OBJECTS.remove(objectName.toLowerCase());
        return Optional.of(Node.nil());
    }

    public static Optional<Interpreter> object(String name) {
        return Optional.ofNullable(OBJECTS.get(name.toLowerCase()));
    }

    public static void clear() {
        OBJECTS.clear();
    }

    private String objectName(Node node) {
        if (node.type().equals(NodeType.SYMBOL)) {
            return node.toSymbolWord().getSymbol();
        }
        if (node.type().equals(NodeType.QUOTE)) {
            return node.toQuotedWord().getQuote();
        }
        throw new NodeTypeException(node, node.type(), NodeType.SYMBOL, NodeType.QUOTE);
    }

    @Override
    public Interpreter registerProcedures(Interpreter interpreter) {
        interpreter.env().define(new Procedure("create", this::create, "__name__"));
        interpreter.env().define(new Procedure("disband", this::disband, "__name__"));
        return interpreter;
    }
}
