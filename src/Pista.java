import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

// Controlador de hilos
public class Pista {
    public static final int LADO = 28;

    private final int meta;
    private final List<Corredor> corredores;
    private final HashSet<HiloCorredor> procesos;

    private String ganador;
    private boolean iniciada;
    private int secuencia;

    private boolean acelerarTodos = false;

    private static final Color[] COLORES = {
    Color.BLUE, Color.ORANGE, Color.MAGENTA, Color.CYAN, Color.RED, Color.GREEN
    };
    private int indiceColor = 0;
    
    // Alterna entre Azul/Amarillo (true) y Rojo/Verde (false) al reiniciar
    private boolean primary = true;

    public Pista(int meta) {
        this.meta = meta;
        corredores = new ArrayList<>();
        procesos = new HashSet<>();
    }
    
    public int meta() {
        return meta;
    }

    public synchronized void agregar(Corredor c) {
        if (iniciada) {
            throw new IllegalStateException("Carrera iniciada");
        }
        corredores.add(c);
    }

    public synchronized void iniciar() {
        if (iniciada) {
            return;
        }

        iniciada = true;
        for (Corredor c : corredores) {
            HiloCorredor hilo = new HiloCorredor(this, c);
            hilo.start();
            procesos.add(hilo);
        }
    }

    public synchronized boolean avanzar(Corredor c) {
        if (ganador != null) {
            return false;
        }

        c.x = Math.min(meta - LADO, c.x + c.paso());

        if (c.x + LADO >= meta) {
            ganador = c.nombre;
        }
        return ganador == null;
    }

    public synchronized long pausa(Corredor c) {
        return c.pausa();
    }

    public record Estado(String nombre, int x, Color color) {}

    public record Vista(List<Estado> corredores, String ganador) {}

    public synchronized Vista vista() {
        return new Vista(
            corredores.stream().map(c -> new Estado(c.nombre, c.x, c.color)).toList(), 
            ganador
        );
    }

    public synchronized void clonar(String nombre) {
        if (!iniciada || ganador != null) {
            return;
        }
        for (Corredor c : corredores) {
            if (c.nombre.equals(nombre)) {
                Corredor clone = c.copiar(nombre + " - " + (++secuencia));
                clone.acelerar(acelerarTodos);
                corredores.add(clone);

                // Solo arrancamos un hilo para el nuevo clon
                HiloCorredor hilo = new HiloCorredor(this, clone);
                hilo.start();
                procesos.add(hilo);
                return;
            }
        }
    }

    public synchronized void reiniciar() {
        ganador = null;
        iniciada = false;
        secuencia = 0;
        acelerarTodos = false;

        for (HiloCorredor proceso : procesos) {
            proceso.interrupt();
        }
        procesos.clear();
        corredores.clear();

        Color colorA = primary ? Color.BLUE : Color.RED;
        Color colorB = primary ? Color.YELLOW : Color.GREEN;

        corredores.add(new Corredor("A", 0, colorA));
        corredores.add(new Corredor("B", 0, colorB));
        
        primary = !primary;

        iniciar();
    }

    public synchronized void acelerar(String nombre) {
        for (Corredor corredor : corredores) {
            boolean debeAcelerar = ganador == null && (acelerarTodos || corredor.nombre.equals(nombre));
            corredor.acelerar(debeAcelerar);
        }
    }


    public synchronized boolean alternarAcelerarTodos() {
        acelerarTodos = !acelerarTodos;
        for (Corredor corredor : corredores) {
            corredor.acelerar(ganador == null && acelerarTodos);
        }
        return acelerarTodos;
    }

    public synchronized void cambiarColoresCorredores() {
    indiceColor = (indiceColor + 1) % COLORES.length;
    Color nuevoColor = COLORES[indiceColor];
    for (Corredor corredor : corredores) {
        corredor.cambiarColor(nuevoColor);
    }
}
}