package historial;

public class NodoDobleHistorial {
    private RegistroOperacion registro;
    private NodoDobleHistorial anterior;
    private NodoDobleHistorial siguiente;

    public NodoDobleHistorial(RegistroOperacion registro) {
        this.registro = registro;
    }

    public RegistroOperacion getRegistro() { 
        return registro; 
    }

    public void setRegistro(RegistroOperacion registro) { 
        this.registro = registro; 
    }

    public NodoDobleHistorial getAnterior() { 
        return anterior; 
    }

    public void setAnterior(NodoDobleHistorial anterior) { 
        this.anterior = anterior; 
    }

    public NodoDobleHistorial getSiguiente() { 
        return siguiente; 
    }

    public void setSiguiente(NodoDobleHistorial siguiente) { 
        this.siguiente = siguiente; 
    }
}