/*
 * Tai-e: A Static Analysis Framework for Java
 *
 * Copyright (C) 2022 Tian Tan <tiantan@nju.edu.cn>
 * Copyright (C) 2022 Yue Li <yueli@nju.edu.cn>
 *
 * This file is part of Tai-e.
 *
 * Tai-e is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License
 * as published by the Free Software Foundation, either version 3
 * of the License, or (at your option) any later version.
 *
 * Tai-e is distributed in the hope that it will be useful,but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General
 * Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with Tai-e. If not, see <https://www.gnu.org/licenses/>.
 */

package pascal.taie.analysis.pta.core.cs.element;

import org.junit.jupiter.api.Test;
import pascal.taie.analysis.graph.flowgraph.FlowKind;
import pascal.taie.analysis.pta.core.solver.PointerFlowEdge;
import pascal.taie.language.type.NullType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class PointerTest {

    @Test
    void testParallelEdges() {
        Pointer source = pointer(0);
        Pointer target = pointer(1);
        PointerFlowEdge cast = new PointerFlowEdge(FlowKind.CAST, source, target);
        PointerFlowEdge ret = new PointerFlowEdge(FlowKind.RETURN, source, target);
        source.addEdge(cast);
        source.addEdge(ret);
        assertEquals(2, source.getOutDegree());

        // The same lookup must work after indexing and after removal.
        for (int i = 2; i < 20; ++i) {
            source.addEdge(new PointerFlowEdge(FlowKind.CAST, source, pointer(i)));
        }
        assertSame(cast, source.addEdge(new PointerFlowEdge(FlowKind.CAST, source, target)));
        source.removeEdgesIf(e -> e == cast);
        assertSame(ret, source.addEdge(new PointerFlowEdge(FlowKind.RETURN, source, target)));
        PointerFlowEdge replacement = new PointerFlowEdge(FlowKind.CAST, source, target);
        assertSame(replacement, source.addEdge(replacement));
        assertEquals(20, source.getOutDegree());
    }

    private static Pointer pointer(int index) {
        return new MockPointer(() -> "test", index, NullType.NULL, index);
    }
}
