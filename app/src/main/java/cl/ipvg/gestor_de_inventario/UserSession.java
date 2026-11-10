package cl.ipvg.gestor_de_inventario;

public class UserSession {
    private static UserSession instancia;
    private Worker workerActual;

    private UserSession() {}

    public static synchronized UserSession getInstancia() {
        if (instancia == null) {
            instancia = new UserSession();
        }
        return instancia;
    }

    public Worker getWorkerActual() {
        return workerActual;
    }

    public void setWorkerActual(Worker worker) {
        this.workerActual = worker;
    }

    public void cerrarSesion() {
        this.workerActual = null;
    }
}
