package com.empresa.tareas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TareasAppApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void test1() {
        int x = 1 + 1;
        System.out.println("Test pasado: " + x);
    }

    @Test
    void testCrearTarea() {
        String titulo = "mi tarea";
        assert titulo != null;
    }
}
