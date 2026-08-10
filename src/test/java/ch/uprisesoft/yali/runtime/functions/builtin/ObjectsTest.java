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
package ch.uprisesoft.yali.runtime.functions.builtin;

import ch.uprisesoft.yali.ast.node.Node;
import ch.uprisesoft.yali.helper.ObjectMother;
import ch.uprisesoft.yali.runtime.interpreter.Interpreter;
import ch.uprisesoft.yali.runtime.interpreter.UnthreadedInterpreter;
import ch.uprisesoft.yali.runtime.io.InputGenerator;
import ch.uprisesoft.yali.runtime.io.OutputObserver;
import ch.uprisesoft.yali.runtime.procedures.builtin.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

public class ObjectsTest {

    private UnthreadedInterpreter it;

    @BeforeEach
    public void setUp() {
        OutputObserver oo = output -> {
        };
        InputGenerator ig = new InputGenerator() {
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
        Objects.clear();
    }

    @Test
    public void testCreateCreatesObjectInterpreter() {
        it.run(it.read("make \"shared \"visible"));
        Node res = it.run(it.read("create \"bob"));

        assertThat(res.toQuotedWord().getQuote(), is("bob"));
        assertThat(Objects.object("bob").isPresent(), is(true));

        Interpreter created = Objects.object("bob").get();
        Node objectResult = created.run(created.read("print :shared"));
        assertThat(objectResult.toString(), is("[visible]"));
    }

    @Test
    public void testDisbandRemovesObjectInterpreter() {
        it.run(it.read("create \"bob"));
        it.run(it.read("disband \"bob"));

        assertThat(Objects.object("bob").isPresent(), is(false));
    }

    @Test
    public void testObjectsDoNotShareLocalNamespace() {
        it.run(it.read("create \"bob"));
        it.run(it.read("create \"alice"));

        Interpreter bob = Objects.object("bob").get();
        Interpreter alice = Objects.object("alice").get();

        bob.run(bob.read("make \"local_only \"yes"));

        assertThat(bob.env().thingable("local_only"), is(true));
        assertThat(alice.env().thingable("local_only"), is(false));
    }
}
