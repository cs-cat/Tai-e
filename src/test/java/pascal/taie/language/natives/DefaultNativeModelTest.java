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

package pascal.taie.language.natives;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pascal.taie.Main;
import pascal.taie.World;
import pascal.taie.ir.stmt.New;
import pascal.taie.language.classes.JMethod;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class DefaultNativeModelTest {

    @BeforeAll
    static void buildWorld() {
        Main.buildWorld("-cp", "src/test/resources/world", "--input-classes", "Types");
    }

    @ParameterizedTest
    @CsvSource({
            "getDeclaredFields0, java.lang.reflect.Field",
            "getDeclaredMethods0, java.lang.reflect.Method",
            "getDeclaredConstructors0, java.lang.reflect.Constructor"
    })
    void testDeclaredMembers(String name, String elementType) {
        String signature = "<java.lang.Class: " + elementType + "[] " + name + "(boolean)>";
        JMethod method = World.get().getClassHierarchy().getJREMethod(signature);
        assertNotNull(method);
        Set<String> allocated = method.getIR().stmts()
                .filter(New.class::isInstance)
                .map(New.class::cast)
                .map(stmt -> stmt.getRValue().getType().toString())
                .collect(Collectors.toSet());
        assertEquals(Set.of(elementType + "[]", elementType), allocated);
    }
}
