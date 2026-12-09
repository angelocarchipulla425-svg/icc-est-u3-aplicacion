
import java.awt.Color;
import java.util.concurrent.ThreadLocalRandom;

public class Corredor{
    
    final String nombre;
    final Color color;
    int x;

    public Corredor(String nombre, int x, Color color) {
        this.nombre = nombre;
        this.x = x;
        this.color = color;
    }

    public int paso(){
        return ThreadLocalRandom.current().nextInt(3, 12);
    }

    public int pausa(){
        return ThreadLocalRandom.current().nextInt(60, 160);
    }

    //En lugar de implementar la interface Clonable
    /**
     * 
     * Patrón prototype para clonar mi Corredor con un metodo
     * explicito.
     * copiar()
     * y no use la interface Clonable
     * @param name
     * @return
     */
    public Corredor copiar(String name) {
        return new Corredor(name, this.x, this.color);
    }
}
