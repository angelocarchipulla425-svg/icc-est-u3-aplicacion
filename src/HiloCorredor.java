/**
 * 
 * HiloCorredor clase hilo
 */
public class HiloCorredor extends Thread{
    
    private final Pista pista;
    private final Corredor corredor;

    // Inyectar dependencias
    public HiloCorredor(Pista pista, Corredor corredor){
        super(corredor.nombre);
        this.corredor = corredor;
        this.pista = pista;
    }

    // Al ser u nhilo
    // sobreescribimos el método run

    @Override
    public void run() {
        try {
            while(pista.avanzar(corredor)){
                Thread.sleep(pista.pausa(corredor));
            }
        } catch (Exception e) {
            Thread.currentThread().interrupt();
        }
    }
}
