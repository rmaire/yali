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
package ch.uprisesoft.yali.runtime.interpreter;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.helper.ObjectMother;
import ch.uprisesoft.yali.runtime.io.InputGenerator;
import ch.uprisesoft.yali.runtime.io.OutputObserver;
import ch.uprisesoft.yali.runtime.procedures.builtin.MockTurtleManager;
import ch.uprisesoft.yali.scope.Scope;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 *
 * @author uprisesoft@gmail.com
 */
public class InterpreterForkTest {

    private java.util.List<String> outputs;

    private UnthreadedInterpreter it;
    private UnthreadedInterpreter fork;

    private OutputObserver oo;
    private InputGenerator ig;

    public InterpreterForkTest() {
    }

    @BeforeEach
    public void setUp() {

        outputs = new ArrayList<>();

        oo = output -> {
			outputs.add(output);
		};

        ig = new InputGenerator() {

            @Override
            public String request() {
                return "requestedinput";
            }

            @Override
            public String requestLine() {
                return "requestedinputline";
            }
        };

        it = new ObjectMother().getInterpreter(oo, ig);
        fork = new ObjectMother().fork(it, oo, ig);
    }

    @Test
    public void testRootScopesAteSame(){
        assertThat(it.env().first().equals(fork.env().first()), is(true));
    }

    @Test
    public void testMakeWorks(){
        String input = "make \"test true";

        it.run(it.read(input));

        assertThat(fork.env().thingable("test"), is(true));
    }

    @Test
    public void testToWorks(){
        String input = "to testit\n"
                + "print \"Hello\n"
                + "end\n";

        it.run(it.read(input));

        assertThat(fork.env().thingable("testit"), is(true));
    }

    @Test
    public void testForkedInterpreter() {
        StringBuilder sb = new StringBuilder();
        sb.append("fd 60 rt 120 fd 60 rt 120 fd 60 rt 120 turtlepos").append("\n");
        Node res = fork.run(fork.read(sb.toString()));
        assertThat(res.toString(), is("[0 0]"));
    }

    @Test
    public void testForkedEnv() {
        StringBuilder sb = new StringBuilder();
        sb.append("make \"first_programmer \"Ada_Lovelace").append("\n");
        it.run(it.read(sb.toString()));

        sb = new StringBuilder();
        sb.append("print :first_programmer").append("\n");
        Node res = fork.run(fork.read(sb.toString()));
        assertThat(res.toString(), is("[Ada_Lovelace]"));
    }

    @Test
    public void testForkedProcedure1() {
        String input = "to TESTPROC\n"
                + "print \"Hello\n"
                + "end\n";

        it.run(it.read(input));

        input = "TESTPROC\n";

        fork.run(fork.read(input));

        assertThat(outputs.size(), is(1));
        assertThat(outputs.get(0), is("Hello\n"));
    }

    @Test
    public void testForkedProcedure2() {

        String input = "to testit :testparam\n"
                + "print :testparam\n"
                + "end\n"
                + "testit \"Hello1\n";

        it.run(it.read(input));

        input = "testit \"Hello2\n";

        Node prog = fork.read(input);
        Node res = fork.run(prog);

        assertThat(outputs.size(), is(2));
        assertThat(outputs.get(0), is("Hello1\n"));
    }

    @Test
    public void testScopeDefinitions() {
        it.loadStdLib(oo, ig);
        MockTurtleManager mtm = new MockTurtleManager();
        mtm.registerProcedures(it);
        fork.env().push(new Scope("fork"));

        String input1 = "to testit\n"
                + "print \"Hello\n"
                + "end\n";
        it.run(it.read(input1));

        String input2 = "to testit\n"
                + "print \"World!\n"
                + "end\n";
        fork.run(fork.read(input2));

        fork.run(fork.read("testit"));
        it.run(it.read("testit"));

        assertThat(outputs.size(), is(2));
        assertThat(outputs.get(0), is("World!\n"));
        assertThat(outputs.get(1), is("Hello\n"));
    }

    @Test
    public void testCloneStillSharesExistingState() {
        it.run(it.read("make \"shared_name \"Ada"));

        Node res = fork.run(fork.read("print :shared_name"));

        assertThat(res.toString(), is("[Ada]"));
    }
}
