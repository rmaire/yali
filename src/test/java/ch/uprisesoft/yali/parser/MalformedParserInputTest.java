package ch.uprisesoft.yali.parser;

import ch.uprisesoft.yali.exception.TokenTypeException;
import ch.uprisesoft.yali.exception.UnexpectedCharacterException;
import ch.uprisesoft.yali.helper.ObjectMother;
import ch.uprisesoft.yali.runtime.interpreter.UnthreadedInterpreter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class MalformedParserInputTest {

    private UnthreadedInterpreter interpreter;

    @BeforeEach
    void setUp() {
        interpreter = new ObjectMother().getInterpreter();
    }

    @Test
    void rejectsUnclosedParenthesis() {
        assertThrows(TokenTypeException.class,
                () -> interpreter.read("(print \"hello"));
    }

    @Test
    void rejectsUnclosedList() {
        assertThrows(TokenTypeException.class,
                () -> interpreter.read("[1 2 3"));
    }

    @Test
    void rejectsUnmatchedClosingBracket() {
        assertThrows(UnexpectedCharacterException.class,
                () -> interpreter.read("1 2]"));
    }

    @Test
    void rejectsProcedureMissingEnd() {
        assertThrows(TokenTypeException.class,
                () -> interpreter.read("to broken\nprint \"hello\n"));
    }

    @Test
    void rejectsDanglingOperator() {
        assertThrows(RuntimeException.class,
                () -> interpreter.read("1 +"));
    }
}
