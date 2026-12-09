import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

//Controlador de hilos
public class Pista {
    public static final int LADO = 28;

    private final int meta;
    private final List<Corredor> corredores;

    private String ganador;
    private boolean iniciada;

    private int secuencia;


    public Pista(int meta){
        this.meta = meta;
        corredores = new ArrayList<>();
    }
    
    public int meta(){
        return meta;
    }

    public synchronized void agregar(Corredor c) {
        if(iniciada) {
            throw new IllegalStateException("Carrera iniciada");
        }
        corredores.add(c);
    }

    public synchronized void iniciar(){
        if(iniciada) {
            return;
        }

        iniciada = true;
        for (Corredor c : corredores) {
            new HiloCorredor(this, c).start();
        }

    }

    public synchronized boolean avanzar(Corredor c) {
        if(ganador != null){
            return false;
        }

        // ve cual es el número menor de ambos(asegura que agarre siempre el 72, ya que
        // un número randomico puede pasarse de 72)
        c.x = Math.min(meta - LADO, c.x + c.paso());

        if(c.x + LADO >= meta){
            ganador = c.nombre;
        }
        return ganador == null;
    }

    public synchronized long pausa(Corredor c) {
        return c.pausa();
    }


    public record Estado(String nombre, int x, Color color) {

    }

    public record Vista(List<Estado> corredores, String ganador){

    }

    public synchronized Vista vista(){
        return new Vista(corredores.stream().map(c -> new Estado(c.nombre, c.x, c.color)).toList(), ganador);
    }

    public synchronized void clonar(String nombre){
        if(!iniciada || ganador != null){
            return;
        }
        for (Corredor c : corredores) {
            // Clonado la instancia de un corredor (info que está dentro del hilo)
            if(c.nombre.equals(nombre)){
                Corredor clone = c.copiar(nombre + " - " + (++secuencia));
                corredores.add(clone);

                // Nuevo hilo con la info del corredor clonado 
                new HiloCorredor(this, clone).start();

                return;
            }
        }
    }
}
