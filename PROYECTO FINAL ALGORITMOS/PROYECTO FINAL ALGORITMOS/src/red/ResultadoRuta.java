package red;

import java.util.List;

public class ResultadoRuta {
    
    private final boolean encontrada;
    private final int distanciaTotalKm;
    private final List<String> camino;

    public ResultadoRuta(boolean encontrada, int distanciaTotalKm, List<String> camino) {
        this.encontrada = encontrada;
        this.distanciaTotalKm = distanciaTotalKm;
        this.camino = camino;
    }

    public boolean encontrada() { 
        return encontrada; 
    }
    public int getDistanciaTotalKm() { 
        return distanciaTotalKm; 
    }

    public List<String> getCamino() { 
        return camino; 
    }


}