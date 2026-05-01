package entidades;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Cancion {
    private String titulo;
    private String duracion;
    @JsonProperty("año")
    private String año;
    private String genero;

    public Cancion() {}

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDuracion() {
        return duracion;
    }

    public void setDuracion(String duracion) {
        this.duracion = duracion;
    }

    public String getAño() {
        return año;
    }

    public void setAño(String año) {
        this.año = año;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }
}