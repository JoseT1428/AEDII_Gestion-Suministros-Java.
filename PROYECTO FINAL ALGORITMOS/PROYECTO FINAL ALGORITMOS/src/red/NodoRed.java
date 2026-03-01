package red;

public class NodoRed {
    
    private final String codigoSede;
    private String nombreSede;

    private int posX;
    private int posY;

    public NodoRed(String codigoSede, String nombreSede) {
        this.codigoSede = codigoSede;
        this.nombreSede = nombreSede;
    }

    public String getCodigoSede() { 
        return codigoSede; 
    }

    public String getNombreSede() { 
        return nombreSede; 
    }

    public void setNombreSede(String nombreSede) { 
        this.nombreSede = nombreSede; 
    }



    public int getPosX() { 
        return posX; 
    }

    public int getPosY() { 
        return posY; 
    }

    public void setPosX(int x) { 
        this.posX = x; 
    }

    public void setPosY(int y) { 
        this.posY = y; 
    }


}